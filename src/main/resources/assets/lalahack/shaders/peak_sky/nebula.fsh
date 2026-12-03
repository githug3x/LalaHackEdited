#version 150
uniform sampler2D Panorama;
uniform mat4 InverseProjection;
uniform mat4 InverseView;
uniform float Brightness;
uniform float Rotation;
in vec2 uv;
out vec4 fragColor;
const float PI=3.141592653589793;
vec3 sphereSample(vec2 t){
    vec3 base=texture(Panorama,t).rgb;
    // Narrow wrap blend removes a hard join from a display-preview panorama.
    float edge=min(t.x,1.0-t.x);
    if(edge<0.0125){vec3 opposite=texture(Panorama,vec2(1.0-t.x,t.y)).rgb;float weight=smoothstep(0.0,0.0125,edge);base=mix((base+opposite)*0.5,base,weight);}
    // This input is a user-confirmed display preview, not a calibrated HDR master.
    // Fade non-spherical pole detail into an azimuth-averaged cloud color, not a black tip.
    float pole=min(t.y,1.0-t.y);
    if(pole<0.16){
        vec3 cap=vec3(0.0);float row=clamp(t.y,0.08,0.92);
        for(int i=0;i<8;i++)cap+=texture(Panorama,vec2((float(i)+0.5)/8.0,row)).rgb;
        base=mix(cap/8.0,base,smoothstep(0.0,0.16,pole));
    }
    return base;
}
void main(){
    vec4 eye=InverseProjection*vec4(uv*2.0-1.0,1.0,1.0);
    vec3 d=normalize(mat3(InverseView)*eye.xyz);
    float c=cos(Rotation),s=sin(Rotation);d=vec3(c*d.x-s*d.z,d.y,s*d.x+c*d.z);
    vec2 t=vec2(atan(d.z,d.x)/(2.0*PI)+0.5,0.5-asin(clamp(d.y,-1.0,1.0))/PI);
    fragColor=vec4(clamp(sphereSample(t)*Brightness,0.0,1.0),1.0);
}
