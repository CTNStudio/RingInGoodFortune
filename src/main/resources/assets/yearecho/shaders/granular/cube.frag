#version 430 core
in vec3 position;
in vec3 texel;
flat in vec4 sprite;
in vec3 lighting;
uniform bool contactPass;
flat in float snow;
layout(binding=0) uniform sampler2D atlas;
layout(location=0) out vec4 color;
void main() {
    if(contactPass) {
        float weight=1.-smoothstep(.08,1.,dot(texel.xy,texel.xy));
        color=vec4(.055,.04,.023,.14*weight*texel.z);
        return;
    }
    vec3 normal=normalize(cross(dFdx(position),dFdy(position)));
    vec3 face=cross(dFdx(texel),dFdy(texel));
    vec3 axis=abs(face);
    vec3 local=texel+vec3(8.,0.,8.);
    vec2 plane;
    if(axis.y>max(axis.x,axis.z))plane=vec2(local.x,face.y>0.?local.z:-local.z);
    else if(axis.x>axis.z)plane=vec2(face.x>0.?-local.z:local.z,-local.y);
    else plane=vec2(face.z>0.?local.x:-local.x,-local.y);
    vec2 uv=mix(sprite.xy,sprite.zw,clamp(fract(plane/16.),vec2(.001),vec2(.999)));
    vec4 sampleColor=textureLod(atlas,uv,0.);
    if(sampleColor.a<.1)discard;
    float side=dot(normal*normal,vec3(.60,normal.y>0.?1.:.5,.80));
    float diffuse=mix(side,1.,mix(.36,.68,snow));
    vec3 view=normalize(-position);
    float glint=pow(max(0.,dot(reflect(-normalize(vec3(.3,1.,.2)),normal),view)),32.);
    color=vec4(lighting*(sampleColor.rgb*diffuse+snow*glint*.08),1.);
}
