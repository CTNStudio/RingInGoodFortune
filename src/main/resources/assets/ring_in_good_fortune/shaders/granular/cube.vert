#version 430 core
struct Group { vec4 origin; vec4 rotation; vec4 uv; vec4 ranges; vec4 props; };
struct Grain { vec4 pose; vec4 drift; };
layout(std430,binding=0) readonly buffer Groups { Group groups[]; };
layout(std430,binding=3) readonly buffer OutputGrains { Grain grains[]; };
uniform mat4 viewProjection;
struct Body { vec4 center; vec4 rotation; vec4 speed; vec4 omega; ivec4 link; vec4 nextSpin; };
layout(std430,binding=4) readonly buffer Contacts { int heads[8192]; Body bodies[]; };
uniform int rigidLimit;
out vec3 position;
out vec3 texel;
flat out vec4 sprite;
flat out float brightness;
vec3 rotateBy(vec4 orientation,vec3 point) {
    return point+2.*cross(orientation.xyz,cross(orientation.xyz,point)+orientation.w*point);
}
void main() {
    Grain grain=grains[gl_InstanceID];
    Group group=groups[int(grain.drift.w)];
    vec3 corner=vec3(gl_VertexID&1,(gl_VertexID>>1)&1,(gl_VertexID>>2)&1)-.5;
    texel=corner+grain.pose.xyz;
    float angle=grain.pose.w;
    int slot=int(group.props.w)+gl_InstanceID-int(group.ranges.x);
    if(group.origin.w==1. && slot<rigidLimit) {
        corner=rotateBy(bodies[slot].rotation,corner);
    } else if(angle!=0.) {
        float cosine=cos(angle),sine=sin(angle);
        corner.xy=mat2(cosine,sine,-sine,cosine)*corner.xy;
    }
    position=group.origin.xyz+rotateBy(group.rotation,grain.pose.xyz+corner)/16.;
    sprite=group.uv;
    brightness=group.props.x;
    gl_Position=viewProjection*vec4(position,1.);
}
