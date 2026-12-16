#version 430 core
struct Group {
    vec4 origin, rotation, uv, ranges, props, travel, launch, scene, transfer;
};
struct State {
    vec4 pose, previous, rotation, oldRotation, velocity, spin;
};
struct Grain { vec4 pose; vec4 drift; };
layout(std430,binding=0) readonly buffer Groups { Group groups[]; };
layout(std430,binding=5) readonly buffer Environment { float data[]; };
vec3 turn(vec4 q,vec3 p) {
    return p+2.*cross(q.xyz,cross(q.xyz,p)+q.w*p);
}
float noise(uint key) {
    key ^= key >> 16; key *= 0x7feb352du; key ^= key >> 15; key *= 0x846ca68bu; key ^= key >> 16;
    return float(key & 65535u)/65535.0-.5;
}
layout(std430,binding=2) readonly buffer History { State history[]; };
layout(std430,binding=3) readonly buffer OutputGrains { Grain grains[]; };
layout(binding=1) uniform sampler2D lightmap;
uniform bool useLightmap;
uniform mat4 viewProjection;
uniform float alpha;
out vec3 position;
out vec3 texel;
flat out vec4 sprite;
flat out vec3 lighting;
flat out float snow;

vec2 sampleLight(int base,ivec3 cell) {
    float value=data[base+4+cell.x+5*cell.y+25*cell.z];
    return vec2(mod(value,16.),floor(value/16.));
}
vec3 lightAt(Group group,vec3 p) {
    if(group.scene.y==0.)return vec3(group.props.x);
    int base=int(group.scene.x);
    vec3 origin=vec3(data[base],data[base+1],data[base+2]);
    vec3 cell=clamp((p-origin)/16.,vec3(0),vec3(3.999));
    vec3 t=fract(cell);
    vec2 light=vec2(0);
    for(int i=0;i<8;i++) {
        ivec3 offset=ivec3(i&1,(i>>1)&1,i>>2);
        vec3 weight=mix(1.-t,t,vec3(offset));
        light+=sampleLight(base,ivec3(cell)+offset)*(weight.x*weight.y*weight.z);
    }
    if(useLightmap)return textureLod(lightmap,(light+.5)/16.,0.).rgb;
    return vec3(.06+.94*max(light.x,light.y)/15.);
}
void main() {
    Grain grain=grains[gl_InstanceID];
    Group group=groups[int(grain.drift.w)];
    int slot=int(grain.pose.w);
    State s=history[slot];
    if(s.pose.w<0.) {
        gl_Position=vec4(2.,2.,2.,1.);
        return;
    }
    vec3 corner=vec3(gl_VertexID&1,(gl_VertexID>>1)&1,(gl_VertexID>>2)&1)-.5;
    vec3 p=mix(s.previous.xyz,s.pose.xyz,alpha);
    vec4 q=s.rotation;
    if(dot(s.oldRotation,q)<0.)q=-q;
    q=normalize(mix(s.oldRotation,q,alpha));
    int local=gl_InstanceID-int(group.ranges.x);
    uint key=uint(group.props.z)*4099u+uint(local)*3u;
    texel=corner+vec3(local%16,local/256,local/16%16)+.5;
    float scale=group.origin.w>=3. ? 1. : .92;
    position=group.origin.xyz+(p+turn(q,corner)*scale)/16.;
    sprite=group.uv;
    snow=group.props.y;
    float ao=1.-mix(.31,.19,snow)*min(s.previous.w/7.,1.);
    lighting=lightAt(group,p)*ao*(1.+noise(key+7u)*mix(.11,.05,snow));
    gl_Position=viewProjection*vec4(position,1.);
}
