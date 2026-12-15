#version 430 core
in vec3 position;
in vec3 texel;
flat in vec4 sprite;
flat in float brightness;
layout(binding=0) uniform sampler2D atlas;
layout(location=0) out vec4 color;
void main() {
    vec3 normal=normalize(cross(dFdx(position),dFdy(position)));
    vec3 face=cross(dFdx(texel),dFdy(texel));
    vec3 axis=abs(face);
    vec3 local=texel+vec3(8.,0.,8.);
    vec2 plane;
    if(axis.y>max(axis.x,axis.z))plane=vec2(local.x,face.y>0.?local.z:-local.z);
    else if(axis.x>axis.z)plane=vec2(face.x>0.?-local.z:local.z,-local.y);
    else plane=vec2(face.z>0.?local.x:-local.x,-local.y);
    vec2 uv=mix(sprite.xy,sprite.zw,fract(plane/16.));
    vec4 sampleColor=textureLod(atlas,uv,0.);
    if(sampleColor.a<.1)discard;
    color=vec4(sampleColor.rgb*brightness*(.74+.26*normal.y),1.);
}
