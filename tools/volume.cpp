// Build a seamless cloud field. R stores density, G sunlight and B skylight.
// c++ -std=c++17 -O3 volume.cpp -o volume && ./volume | magick ppm:- PNG24:../assets/volume.png
#include <algorithm>
#include <cmath>
#include <cstdint>
#include <cstdio>
using namespace std;
constexpr int N=254, H=64;
float cloud[H][N][N];
float hash3(int x,int y,int z) {
    uint32_t v=uint32_t(x)*1597334677u+uint32_t(y)*3812015801u+uint32_t(z)*2798796415u;
    v ^= v>>16; v*=0x7feb352d; v ^= v>>15; v*=0x846ca68b; v ^= v>>16;
    return float(v)*(1.f/4294967296.f);
}
float mix(float a,float b,float w){return a+(b-a)*w;}
float sat(float a){return clamp(a,0.f,1.f);}
float ease(float x){x=sat(x);return x*x*(3-2*x);}
float noise(float x,float y,float z,int k){
    x*=k;y*=k;z*=k;
    int a=floor(x),b=floor(y),c=floor(z);
    float dx=ease(x-a),dy=ease(y-b),dz=ease(z-c);
    auto row=[&](int j,int l){
        return mix(hash3(a&(k-1),j&(k-1),l),hash3((a+1)&(k-1),j&(k-1),l),dx);
    };
    return mix(mix(row(b,c),row(b+1,c),dy),mix(row(b,c+1),row(b+1,c+1),dy),dz);
}
float build(float x,float y,float z){
    float a=noise(x,y,.37,4), b=noise(x+.74,y+.16,.61,8);
    float top=.115f+.58f*a+.55f*(b-.42f);
    float wx=x+.065f*noise(x+.51,y,z,8), wy=y+.06f*noise(x,y+.6,z,8);
    float shape=0, gain=.245;
    for(int i=8;i<=128;i*=2){
        float v=noise(wx,wy,z,i);
        shape+=gain*(.38f-abs(v*2-1));
        gain*=.54f;
    }
    float d=min(top-z*4,z*4-.04f)+shape;
    return ease(.44f+7.8f*d);
}
void write(float x){putchar(int(255*sat(x)+.5f));}
int main(){
    for(int k=0;k<H;k++)for(int j=0;j<N;j++)for(int i=0;i<N;i++)
        cloud[k][j][i]=build(float(i)/N,float(j)/N,float(k)/N);
    printf("P6\n2048 2048\n255\n");
    for(int y=0;y<2048;y++)for(int x=0;x<2048;x++){
        int k=y/256*8+x/256,i=(x%256-1+N)%N,j=(y%256-1+N)%N;
        float direct=0,sky=0;
        for(int r=1;r<65;r++){
            int layer=k+int(.36f*r+.5f);
            if(layer>=H)break;
            direct+=cloud[layer][(j+r)%N][(i+N-r/2)%N];
            if(k+r<H)sky+=cloud[k+r][j][i];
        }
        write(cloud[k][j][i]);write(expf(-direct*.189f));write(expf(-sky*.18f));
    }
}
