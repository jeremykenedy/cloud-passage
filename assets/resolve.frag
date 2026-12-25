precision highp float;
varying highp vec2 uv;
uniform sampler2D frame;
uniform vec2 pixel;
void main(){
    vec2 d=pixel*.62;
    vec3 c=texture2D(frame,uv).rgb;
    vec3 mean=.25*(texture2D(frame,uv+d).rgb+texture2D(frame,uv-d).rgb
            +texture2D(frame,uv+vec2(d.x,-d.y)).rgb+texture2D(frame,uv+vec2(-d.x,d.y)).rgb);
    vec3 col=mix(c,mean,.82);
    col=col*col*(3.-2.*col)*.23+.77*col;
    gl_FragColor=vec4(col,1.);
}
