#version 150
// Portado do shader "cosmic" do mod original (ramos 0 e 1).
// Sampler0 = atlas do jogo: alpha 254 = area cosmica, 253 = cosmica arco-iris.
// Sampler1 = faixa com os 10 sprites cosmic_0..9 (as "singularidades").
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
vec3 getRainbowColor(float phase, float intensity) {
    float hue = mod(phase + time * 0.001, 1.0);
    hue += sin(phase * 10.0 + time * 0.003) * 0.1 + cos(phase * 15.0 + time * 0.005) * 0.05;
    vec3 rainbow = hsv2rgb(vec3(hue, 1.15, intensity * 2.0));
    return rainbow + vec3(intensity * 0.5);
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
    if (tex.a > 0.999) { fragColor = vec4(tex.rgb * vertexColor.rgb, 1.0) * ColorModulator; return; }
    int useType = tex.a < 0.994 ? 1 : 0;
    int uvtiles = 16;

    vec4 col = vec4(0.02, 0.01, 0.05, 1.0);
    float pulse = mod(time, 400.0) / 400.0;
    if (useType == 1) {
        col.rgb = getRainbowColor(pulse + length(fPos) * 0.1, 0.05);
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

            if (useType == 1) {
                float starPhase = rand1 * 0.1 + rand2 * 0.05 + time * 0.002;
                float intensity = a * (sin(time * 0.005 + rand3) * 0.3 + 0.7);
                vec3 rc = getRainbowColor(starPhase, intensity);
                col.rgb += rc + vec3(intensity * 0.8);
            } else {
                float r = (mod(rand1, 29.0) / 29.0) * 0.3 + 0.4;
                float g = (mod(rand2, 35.0) / 35.0) * 0.4 + 0.6;
                float b = (mod(rand1, 17.0) / 17.0) * 0.3 + 0.7;
                col = col + vec4(r, g, b, 1.0) * a;
            }
        }
    }
    col.rgb *= lightmix;
    col = clamp(col, 0.0, 1.0);
    fragColor = vec4(col.rgb, 1.0) * ColorModulator;
}
