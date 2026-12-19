float worldCohesion(Group g,vec4 surface) {
    float sand=.05+.63*surface.x;
    float snow=.82+.17*max(0.,surface.y);
    return mix(sand,snow,g.props.y)*(g.scene.y<0. ? .25 : 1.);
}

// World batches share a hash table of four-block tiles. All coordinates here are relative
// to the camera's integer tile origin so large world coordinates retain sub-grain precision.
vec3 anchor(Group g) {
    return (g.origin.xyz + vec3(data[0],data[1],data[2]))*16.;
}
int tileAt(vec3 point) {
    ivec3 cell=ivec3(floor(point/64.));
    uint hash=uint(cell.x)*73856093u ^ uint(cell.y)*19349663u ^ uint(cell.z)*83492791u;
    int head=8+int(data[5])*16+int(hash & uint(data[3]));
    for(int t=int(data[head]);t>0;t=int(data[t+3])) {
        if(all(equal(ivec3(data[t],data[t+1],data[t+2]),cell)))return t;
    }
    return 0;
}
vec3 tileLight(int t,vec3 point) {
    vec3 local=clamp(point/16.-vec3(data[t],data[t+1],data[t+2])*4.,vec3(0),vec3(3.9999));
    // Minecraft stores light per block. Neighbouring solid blocks have zero light inside.
    ivec3 cell=ivec3(local);
    float value=data[t+8+cell.x+5*cell.y+25*cell.z];
    return vec3(mod(value,16.),floor(value/16.),0.);
}
