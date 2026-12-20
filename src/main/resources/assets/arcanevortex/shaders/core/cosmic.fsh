#version 150
// Pixels com alpha 254 na textura = area cosmica (mascara embutida no canal alpha).
uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float GameTime;
uniform vec2 ScreenSize;
in vec4 vertexColor;
in vec2 texCoord0;
out vec4 fragColor;

float hash(vec2 p) { return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453); }
float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), f.x), mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), f.x), f.y);
}
float fbm(vec2 p) {
    float v = 0.0, a = 0.5;
    for (int i = 0; i < 4; i++) { v += a * noise(p); p = p * 2.03 + 17.0; a *= 0.5; }
    return v;
}
float stars(vec2 uv, float scale, float t) {
    vec2 g = uv * scale, id = floor(g), f = fract(g) - 0.5;
    float h = hash(id);
    float d = length(f + (vec2(hash(id + 1.3), hash(id + 7.7)) - 0.5) * 0.6);
    float tw = 0.5 + 0.5 * sin(t * 3.0 + h * 40.0);
    return step(0.8, h) * smoothstep(0.14, 0.0, d) * tw;
}
void main() {
    vec4 tex = texture(Sampler0, texCoord0);
    if (tex.a < 0.1) discard;
    vec3 base = tex.rgb * vertexColor.rgb;
    if (tex.a > 0.999) { fragColor = vec4(base, 1.0) * ColorModulator; return; }
    float t = GameTime * 1200.0;
    vec2 uv = gl_FragCoord.xy / ScreenSize.y * 6.0;
    float n = fbm(uv * 2.0 + vec2(t * 0.05, -t * 0.03));
    float n2 = fbm(uv * 3.5 - vec2(t * 0.04, t * 0.06) + n * 2.0);
    vec3 col = vec3(0.02, 0.0, 0.08);
    col += vec3(0.45, 0.10, 0.75) * n * n * 1.4;
    col += vec3(0.05, 0.35, 0.80) * n2 * n2 * 1.4;
    col += vec3(0.90, 0.30, 0.60) * smoothstep(0.5, 1.0, n * n2 * 2.2) * 0.6;
    float s = stars(uv + vec2(t * 0.01, 0.0), 14.0, t) + 0.7 * stars(uv * 1.7 - vec2(0.0, t * 0.015), 26.0, t * 1.3);
    col += vec3(1.0, 0.95, 1.0) * s * 1.8;
    float lum = dot(base, vec3(0.299, 0.587, 0.114));
    col = mix(col, col * (0.55 + lum * 1.0) + base * 0.15, 0.65);
    fragColor = vec4(col, 1.0) * ColorModulator;
}
