precision highp float;
varying highp vec2 uv;
uniform vec2 resolution;

uniform float density,brightness,t,palette;
uniform sampler2D volume,cloudMap;

// Each slice has a one-voxel border, including the wrap at the edges of the field.
vec2 tile(float n){
    return vec2(mod(n,8.0),floor(n/8.0))*.125;
}
vec3 sampleAir(vec3 p){
    float y=clamp(p.y*63.,0.,62.99);
    float a=floor(y);
    vec2 f=(1.5+fract(p.xz*.25)*254.)/2048.;
    return mix(texture2D(volume,tile(a)+f).rgb,texture2D(volume,tile(a+1.)+f).rgb,fract(y));
}
void main(){
    vec2 screen=(2.*uv-1.)*vec2(resolution.x/resolution.y,1.);
    float day=1.-step(.5,abs(palette-1.));
    float dawn=step(1.5,palette);
    vec3 sun=normalize(vec3(-.51,.245+.12*day,1.));
    vec3 eye=vec3(.89+.18*sin(t*.066),.702+.084*cos(.108*t)-.068*(density-1.),.32+.068*t);
    vec3 ray=normalize(vec3(screen.x+.125*cos(.042*t),screen.y-.21+.064*sin(.076*t),1.64));
    float mu=max(0.,dot(ray,sun));
    vec3 blue=mix(vec3(.065,.21,.436),vec3(.028,.32,.715),day);
    blue=mix(blue,vec3(.206,.176,.39),dawn);
    vec3 horizon=mix(vec3(1.,.574,.27),vec3(.72,.84,.98),day);
    horizon=mix(horizon,vec3(1.,.49,.44),dawn);
    vec3 sky=mix(blue,horizon,exp(-max(0.,ray.y)*4.2));
    vec3 key=mix(vec3(1.,.72,.394),vec3(1.,.985,.946),day);
    key=mix(key,vec3(1.,.589,.49),dawn);
    float veil=texture2D(cloudMap,ray.xz/max(.06,ray.y)*.072+vec2(.004*t,0.)).g;
    sky+=.23*key*smoothstep(.48,.91,veil)*smoothstep(.0,.38,ray.y);
    sky+=key*(pow(mu,5.)*.27+pow(mu,72.)*.56+pow(mu,720.)*.75+smoothstep(.99942,.99968,mu)*2.);
    vec3 ambient=mix(vec3(.07,.118,.243),vec3(.213,.345,.58),day);
    ambient=mix(ambient,vec3(.225,.123,.266),dawn);
    vec3 sum=vec3(0.);
    float trans=1.;
    float jitter=fract(52.982*fract(dot(gl_FragCoord.xy,vec2(.06711056,.00583715))));
    float distance=.026;
    float glow=.85+.56*pow(mu,8.);
    for(int j=0;j<23;j++){
        float ds=.047+.151*distance;
        vec3 p=eye+ray*(distance+ds*(.26+.48*jitter));
        if(p.y>1.||p.y<.02)break;
        vec3 air=sampleAir(p);
        if(air.r>.001){
            vec2 coord=vec2(p.x+.3*p.y,p.z-.49*p.y)*.97;
            vec3 w=texture2D(cloudMap,coord+vec2(.001*t,-.003*t)).rgb;
            float d=max(0.,air.r+(w.g+.49*w.b-.804)*.77);
            float light=min(1.,air.g+.27*(1.-d)*air.b);
            vec3 scatter=ambient*(.57+.81*air.b)+key*(.012+light*glow);
            scatter*=.77+.45*w.r;
            scatter=mix(scatter,sky,1.-exp(-.112*distance));
            float alpha=1.-exp(-d*ds*15.);
            sum+=trans*alpha*scatter;
            trans*=1.-alpha;
        }
        if(trans<.012)break;
        distance+=ds;
    }
    vec3 col=(sum+sky*trans)*brightness;
    col=col/(.77+.39*col);
    col*=1.-.13*dot(uv-.5,uv-.5);
    gl_FragColor=vec4(col,1.);
}
