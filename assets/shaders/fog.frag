#ifdef GL_ES
precision mediump float;
#endif

varying vec4 v_color;
varying vec2 v_texCoords;
varying vec2 v_position;

uniform sampler2D u_texture;
uniform vec2 u_center;
uniform float u_radius;
uniform float u_softness;

void main()
{
    float dist = distance(v_position, u_center);
    
    // Calculate alpha: 0.0 (transparent) inside radius, 1.0 (opaque) outside radius + softness
    float startFade = u_radius; 
    float endFade = u_radius + u_softness;
    
    float alpha = smoothstep(startFade, endFade, dist);
    
    // Draw black with the calculated alpha
    // We use v_color.a to allow global transparency if needed (e.g. fading the whole fog effect)
    gl_FragColor = vec4(0.0, 0.0, 0.0, alpha * v_color.a);
}
