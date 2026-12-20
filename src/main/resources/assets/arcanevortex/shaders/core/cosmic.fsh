#version 150
// Baseado no shader "cosmic" do mod original (sprites cosmic_0..9 = singularidades).
// Sampler0 = atlas do jogo. O alpha do pixel guarda: 250 - (tipo*12 + nivel), nivel = forca da mascara (1..11).
//   tipo 0 = cosmico generico (azul/verde)  tipo 1 = Van Sh (fundo preto, estrelas que mudam de cor)
//   tipo 2 = Radiant Sun (interior arco-iris) tipo 3 = Radiant Sun (partes de fora, tambem mudam de cor)
// Sampler1 = faixa com os 10 sprites.
#define M_PI 3.1415926535897932384626433832795
const int cosmiccount = 10;
const int cosmicoutof = 31;
const float lightmix = 1.5;

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform vec4 ColorModulator;
uniform float time;
uniform float yaw;
uniform float pitch;

in vec4 vertexColor;
in vec2 texCoord0;
in vec3 fPos;
out vec4 fragColor;

vec3 hsv2rgb(vec3 c) {
    vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);
    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}
mat4 rotationMatrix(vec3 axis, float angle) {
    axis = normalize(axis);
    float s = sin(angle), c = cos(angle), oc = 1.0 - c;
    return mat4(oc * axis.x * axis.x + c, oc * axis.x * axis.y - axis.z * s, oc * axis.z * axis.x + axis.y * s, 0.0,
                oc * axis.x * axis.y + axis.z * s, oc * axis.y * axis.y + c, oc * axis.y * axis.z - axis.x * s, 0.0,
                oc * axis.z * axis.x - axis.y * s, oc * axis.y * axis.z + axis.x * s, oc * axis.z * axis.z + c, 0.0,
                0.0, 0.0, 0.0, 1.0);
}

void main() {
    vec4 tex = texture(Sampler0, texCoord0);
    if (tex.a < 0.1) discard;
    vec3 base = tex.rgb * vertexColor.rgb;
    if (tex.a > 0.999) { fragColor = vec4(base, 1.0) * ColorModulator; return; }

    int code = 250 - int(tex.a * 255.0 + 0.5);
    int type = code / 12;
    float level = float(code - type * 12) / 11.0;
    float lum = dot(base, vec3(0.299, 0.587, 0.114));
    float h = fract(time * 0.004);

    // cor "de fora" (laterais e bainha): Van Sh fica estatica; Radiant Sun muda de cor, sempre diferente do interior
    vec3 outer = hsv2rgb(vec3(fract(h + 0.27 + lum * 0.12), 0.70, 0.30 + 0.70 * lum));
    if (type == 3) { fragColor = vec4(outer, 1.0) * ColorModulator; return; }

    // face lateral do item 3D: o mapeamento de textura dela e degenerado (derivadas quase paralelas)
    vec2 ux = dFdx(texCoord0), uy = dFdy(texCoord0);
    float la = length(ux), lb = length(uy);
    bool side = (la * lb < 1e-12) || (abs(ux.x * uy.y - ux.y * uy.x) < 0.06 * la * lb);
    if (side) {
        vec3 lilac = mix(base, vec3(0.92, 0.84, 1.0), 0.30);
        fragColor = vec4(type == 2 ? outer : lilac, 1.0) * ColorModulator;
        return;
    }

    int uvtiles = 16;
    float pulse = mod(time, 400.0) / 400.0;
    vec4 col = vec4(0.02, 0.01, 0.05, 1.0);
    if (type == 1) {
        col.rgb = vec3(0.0);
    } else if (type == 2) {
        col.rgb = hsv2rgb(vec3(h, 0.85, 0.16));
    } else {
        col.g = sin(pulse * M_PI * 2.0) * 0.075 + 0.225;
        col.b = cos(pulse * M_PI * 2.0) * 0.05 + 0.3;
    }

    vec4 dir = normalize(vec4(-fPos, 0.0));
    float sb = sin(pitch), cb = cos(pitch);
    dir = normalize(vec4(dir.x, dir.y * cb - dir.z * sb, dir.y * sb + dir.z * cb, 0.0));
    float sa = sin(-yaw), ca = cos(-yaw);
    dir = normalize(vec4(dir.z * sa + dir.x * ca, dir.y, dir.z * ca - dir.x * sa, 0.0));

    for (int i = 0; i < 16; i++) {
        int mult = 16 - i;
        float fj = float(i + 7);
        float rand1 = (fj * fj * 4321.0 + fj * 8.0) * 2.0;
        float fk = float(i + 8);
        float rand2 = (fk * fk * fk * 239.0 + fk * 37.0) * 3.6;
        float rand3 = rand1 * 347.4 + rand2 * 63.4;

        vec3 axis = normalize(vec3(sin(rand1), sin(rand2), cos(rand3)));
        vec4 ray = dir * rotationMatrix(axis, mod(rand3, 2.0 * M_PI));

        float rawu = 0.5 + (atan(ray.z, ray.x) / (2.0 * M_PI));
        float rawv = 0.5 + (asin(clamp(ray.y, -1.0, 1.0)) / M_PI);

        float scale = float(mult) * 0.5 + 2.75;
        float u = rawu * scale;
        float v = (rawv + time * 0.0002) * scale * 0.6;

        int tu = int(mod(floor(u * float(uvtiles)), float(uvtiles)));
        int tv = int(mod(floor(v * float(uvtiles)), float(uvtiles)));

        int position = (171 * tu) + (489 * tv) + (303 * (i + 31)) + 17209;
        int symbol = int(mod(float(position), float(cosmicoutof)));
        int rotation = int(mod(pow(float(tu), float(tv)) + float(tu) + 3.0 + float(tv * i), 8.0));
        bool flip = false;
        if (rotation >= 4) { rotation -= 4; flip = true; }

        if (symbol >= 0 && symbol < cosmiccount) {
            float ru = clamp(mod(u, 1.0) * float(uvtiles) - float(tu), 0.0, 1.0);
            float rv = clamp(mod(v, 1.0) * float(uvtiles) - float(tv), 0.0, 1.0);
            if (flip) ru = 1.0 - ru;
            float oru = ru, orv = rv;
            if (rotation == 1) { oru = 1.0 - rv; orv = ru; }
            else if (rotation == 2) { oru = 1.0 - ru; orv = 1.0 - rv; }
            else if (rotation == 3) { oru = rv; orv = 1.0 - ru; }

            vec2 cosmictex = vec2((float(symbol) + oru) / float(cosmiccount), orv);
            vec4 tcol = texture(Sampler1, cosmictex);
            float a = tcol.r * (0.5 + (1.0 / float(mult))) * (1.0 - smoothstep(0.15, 0.48, abs(rawv - 0.5)));

            if (type == 1) {
                // Van Sh: cada singularidade troca de cor sozinha
                float hue = fract(rand1 * 0.00037 + rand2 * 0.0011 + time * 0.003);
                col.rgb += hsv2rgb(vec3(hue, 0.85, 1.0)) * a * 1.5 + vec3(a * 0.35);
            } else if (type == 2) {
                // Radiant Sun: estrelas na cor complementar do fundo
                float hue = fract(h + 0.5 + (mod(rand1, 13.0) / 13.0 - 0.5) * 0.12);
                col.rgb += hsv2rgb(vec3(hue, 0.90, 1.0)) * a * 1.5 + vec3(a * 0.4);
            } else {
                float r = (mod(rand1, 29.0) / 29.0) * 0.3 + 0.4;
                float g = (mod(rand2, 35.0) / 35.0) * 0.4 + 0.6;
                float b = (mod(rand1, 17.0) / 17.0) * 0.3 + 0.7;
                col = col + vec4(r, g, b, 1.0) * a;
            }
        }
    }
    col.rgb = clamp(col.rgb * lightmix, 0.0, 1.0);
    fragColor = vec4(mix(base, col.rgb, level), 1.0) * ColorModulator;
}
