'use strict';
// Real-time view of the block scenes. The still image stays if WebGL or loading fails.
(async () => {
  const name = document.body.classList.contains('chamber') ? 'chamber' : 'world';
  const canvas = document.createElement('canvas');
  canvas.id = 'gl';
  const gl = canvas.getContext('webgl', { antialias: true });
  if (!gl) return;
  const [scenes, buffer, atlas] = await Promise.all([
    fetch('assets/scenes.json').then((r) => r.json()),
    fetch(`assets/${name}.bin`).then((r) => r.arrayBuffer()),
    // Real textures when they can be fetched, our own atlas when not.
    fetch('assets/scenes.json').then((r) => r.json()).then((j) => window.mcAtlas(j.names)),
  ]);
  const s = scenes[name];
  const [X, Y, Z] = s.size;
  const vox = new Uint8Array(buffer);
  const at = (x, y, z) => (x < 0 || y < 0 || z < 0 || x >= X || y >= Y || z >= Z ? 0 : vox[(x * Y + y) * Z + z]);
  const norm = (v) => { const l = Math.hypot(...v); return v.map((n) => n / l); };
  const sun = s.sun && norm(s.sun[0]);

  function lit(p) {
    for (let t = 0.6; t < 40; t += 0.6) {
      if (at(Math.floor(p[0] + sun[0] * t), Math.floor(p[1] + sun[1] * t), Math.floor(p[2] + sun[2] * t))) return 0;
    }
    return 1;
  }

  // Only faces that touch air become triangles.
  const data = [];
  const rows = scenes.glow.length;
  for (let x = 0; x < X; x++) for (let y = 0; y < Y; y++) for (let z = 0; z < Z; z++) {
    const id = at(x, y, z);
    if (!id) continue;
    for (let axis = 0; axis < 3; axis++) for (const dir of [-1, 1]) {
      const front = [x, y, z];
      front[axis] += dir;
      if (at(...front) || (front[axis] < 0) || (axis === 1 && dir < 0 && y === 0)) continue;
      const u = (axis + 1) % 3, v = (axis + 2) % 3;
      const centre = [x + 0.5, y + 0.5, z + 0.5];
      centre[axis] += dir * 0.51;
      const normal = [0, 0, 0];
      normal[axis] = dir;
      const shade = axis === 1 ? 1 : axis === 2 ? 0.86 : 0.72;
      let light = s.ambient.map((a) => a * shade);
      if (sun) {
        const facing = Math.max(0, sun[0] * normal[0] + sun[1] * normal[1] + sun[2] * normal[2]);
        if (facing && lit(centre)) light = light.map((l, i) => l + s.sun[1][i] * facing);
      }
      const column = axis === 1 ? (dir > 0 ? 1 : 2) : 0;
      const corners = [[0, 0], [1, 0], [1, 1], [0, 1]].map(([cu, cv]) => {
        const p = [x, y, z];
        p[axis] += dir > 0 ? 1 : 0;
        p[u] += cu;
        p[v] += cv;
        const solid = (du, dv) => { const q = [...front]; q[u] += du; q[v] += dv; return at(...q) ? 1 : 0; };
        const su = cu ? 1 : -1, sv = cv ? 1 : -1;
        const a = solid(su, 0), b = solid(0, sv);
        const ao = 1 - 0.17 * (a && b ? 3 : a + b + solid(su, sv));
        const colour = light.slice();
        for (const [pos, c, radius] of s.lights) {
          const to = pos.map((n, i) => n - p[i]);
          const r2 = to[0] ** 2 + to[1] ** 2 + to[2] ** 2;
          const lambert = Math.max(0, (to[axis] * dir) / Math.sqrt(r2 + 1e-9)) * 0.75 + 0.25;
          c.forEach((n, i) => { colour[i] += n * lambert / (1 + r2 / radius ** 2); });
        }
        const [fx, fy, fz] = [p[0] - x, p[1] - y, p[2] - z];
        const tu = axis === 0 ? fz : fx;
        const tv = axis === 1 ? fz : 1 - fy;
        const tex = [(column + 0.01 + tu * 0.98) / 3, (id - 1 + 0.01 + tv * 0.98) / rows];
        const rgb = scenes.glow[id - 1] ? [1.08, 1.08, 1.08] : colour.map((n) => n * ao);
        return [...p, ...tex, ...rgb];
      });
      for (const i of [0, 1, 2, 0, 2, 3]) data.push(...corners[i]);
    }
  }

  // A square moon and stars, drawn with the snow texture.
  if (name === 'world') {
    const square = (x, y, z, size, r, g, b) => {
      const corner = (u, v) => [x + u * size, y + v * size, z, (0.2 + u * 0.5) / 3, (9.2 + v * 0.5) / rows, r, g, b];
      for (const [u, v] of [[0, 0], [1, 0], [1, 1], [0, 0], [1, 1], [0, 1]]) data.push(...corner(u, v));
    };
    const random = (i) => { const h = Math.sin(i * 12.9898) * 43758.5453; return h - Math.floor(h); };
    square(112, 42, 120, 8, 1.25, 1.28, 1.35);
    for (let i = 0; i < 220; i++) {
      const b = 0.55 + random(i + 7) * 0.6;
      square(-60 + random(i) * 270, 30 + random(i + 1000) * 95, 165, 0.25 + random(i + 3) * 0.3, b, b, b * 1.15);
    }
  }

  const program = gl.createProgram();
  for (const [type, source] of [
    [gl.VERTEX_SHADER, `attribute vec3 p; attribute vec2 t; attribute vec3 c; uniform mat4 m; uniform vec3 eye;
      varying vec2 vt; varying vec3 vc; varying float d;
      void main() { gl_Position = m * vec4(p, 1.0); vt = t; vc = c; d = distance(p, eye); }`],
    [gl.FRAGMENT_SHADER, `precision mediump float; uniform sampler2D atlas; uniform float fog; uniform vec3 sky;
      varying vec2 vt; varying vec3 vc; varying float d;
      void main() { vec3 col = texture2D(atlas, vt).rgb * vc;
      gl_FragColor = vec4(mix(col, sky, d > 100.0 ? 0.0 : 1.0 - exp(-max(d - 30.0, 0.0) * fog)), 1.0); }`],
  ]) {
    const shader = gl.createShader(type);
    gl.shaderSource(shader, source);
    gl.compileShader(shader);
    gl.attachShader(program, shader);
  }
  gl.linkProgram(program);
  if (!gl.getProgramParameter(program, gl.LINK_STATUS)) return;
  gl.useProgram(program);
  gl.bindBuffer(gl.ARRAY_BUFFER, gl.createBuffer());
  gl.bufferData(gl.ARRAY_BUFFER, new Float32Array(data), gl.STATIC_DRAW);
  [['p', 3, 0], ['t', 2, 12], ['c', 3, 20]].forEach(([attr, size, offset]) => {
    const location = gl.getAttribLocation(program, attr);
    gl.enableVertexAttribArray(location);
    gl.vertexAttribPointer(location, size, gl.FLOAT, false, 32, offset);
  });
  // The atlas height is not a power of two, so no mipmaps and clamped edges.
  gl.bindTexture(gl.TEXTURE_2D, gl.createTexture());
  gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGB, gl.RGB, gl.UNSIGNED_BYTE, atlas);
  for (const [k, val] of [[gl.TEXTURE_MIN_FILTER, gl.NEAREST], [gl.TEXTURE_MAG_FILTER, gl.NEAREST],
    [gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE], [gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE]]) gl.texParameteri(gl.TEXTURE_2D, k, val);
  gl.enable(gl.DEPTH_TEST);
  const uniform = (n) => gl.getUniformLocation(program, n);
  gl.uniform3fv(uniform('sky'), s.sky);
  gl.uniform1f(uniform('fog'), name === 'world' ? 0.0045 : 0);

  const cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]];
  const dot = (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
  function view(eye, look, aspect) {
    const f = norm(look.map((n, i) => n - eye[i]));
    const r = norm(cross(f, [0, 1, 0]));
    const up = cross(r, f);
    // Keep at least the middle of the scene visible on tall phone screens.
    const t = Math.tan((s.fov * Math.PI) / 360);
    const tx = aspect >= 1.2 ? t : t * Math.max(0.6, aspect / 1.2);
    const ty = tx / aspect;
    const near = 0.2, far = 400;
    const a = -(far + near) / (far - near), b = (-2 * far * near) / (far - near);
    const z = [-f[0], -f[1], -f[2]];
    const e = [-dot(r, eye), -dot(up, eye), -dot(z, eye)];
    const col = (i) => [r[i] / tx, up[i] / ty, a * z[i], -z[i]];
    return new Float32Array([...col(0), ...col(1), ...col(2), e[0] / tx, e[1] / ty, a * e[2] + b, -e[2]]);
  }

  document.body.prepend(canvas);
  const still = matchMedia('(prefers-reduced-motion: reduce)').matches;
  let mx = 0, my = 0, sx = 0, sy = 0, flyStart = 0;
  addEventListener('pointermove', (e) => { mx = e.clientX / innerWidth - 0.5; my = e.clientY / innerHeight - 0.5; });
  addEventListener('fly', () => { flyStart = performance.now(); });
  addEventListener('pageshow', () => { flyStart = 0; });
  const born = performance.now();

  function frame(now) {
    const ratio = Math.min(devicePixelRatio || 1, 2);
    const w = Math.round(canvas.clientWidth * ratio), h = Math.round(canvas.clientHeight * ratio);
    if (canvas.width !== w || canvas.height !== h) { canvas.width = w; canvas.height = h; }
    gl.viewport(0, 0, w, h);
    gl.clearColor(...s.sky, 1);
    gl.clear(gl.COLOR_BUFFER_BIT | gl.DEPTH_BUFFER_BIT);
    const eye = s.cam.slice(), look = s.look.slice();
    if (!still) {
      sx += (mx - sx) * 0.05;
      sy += (my - sy) * 0.05;
      eye[0] -= sx * 2.4;
      eye[1] += sy * -1.2 + Math.sin(now / 1800) * 0.12;
      const arrive = Math.max(0, 1 - (now - born) / 1400) ** 3;
      eye[2] -= arrive * 3;
    }
    if (flyStart) {
      const k = Math.min(1, (now - flyStart) / 1300);
      const ease = k * k * (3 - 2 * k);
      eye[2] += ease * 42;
      eye[1] -= ease * 2.4;
      eye[0] += (75.5 - eye[0]) * ease;
      look[1] -= ease * 0.8;
      look[2] += ease * 30;
    }
    gl.uniform3fv(uniform('eye'), eye);
    gl.uniformMatrix4fv(uniform('m'), false, view(eye, look, w / h));
    gl.drawArrays(gl.TRIANGLES, 0, data.length / 8);
    requestAnimationFrame(frame);
  }
  requestAnimationFrame(frame);
})().catch((e) => console.warn('3D view unavailable', e));
