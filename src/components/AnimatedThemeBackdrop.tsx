import { useEffect, useRef } from 'react';
import { ThemeAnimation } from '../lib/themes';

interface AnimatedThemeBackdropProps {
  animation: Exclude<ThemeAnimation, 'none'>;
}

export function AnimatedThemeBackdrop({ animation }: AnimatedThemeBackdropProps) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const prefersReduced =
      typeof window !== 'undefined' &&
      window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;

    let width = 0;
    let height = 0;
    let rafId = 0;
    let startTime = performance.now();

    const resize = () => {
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      width = window.innerWidth;
      height = window.innerHeight;
      canvas.width = Math.floor(width * dpr);
      canvas.height = Math.floor(height * dpr);
      canvas.style.width = `${width}px`;
      canvas.style.height = `${height}px`;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    };

    resize();
    window.addEventListener('resize', resize);

    // Precomputed deterministic-ish particle pools per animation
    const bubbles = Array.from({ length: 24 }, (_, i) => ({
      x: ((i * 97) % 100) / 100,
      y: ((i * 53) % 100) / 100,
      r: 2 + (i % 5) * 1.1,
      speed: 0.015 + (i % 6) * 0.006,
      phase: i * 0.9,
    }));

    const shimmers = Array.from({ length: 20 }, (_, i) => ({
      x: ((i * 73) % 100) / 100,
      y: 0.14 + ((i * 41) % 78) / 100,
      w: 28 + (i % 5) * 14,
      speed: 0.04 + (i % 4) * 0.018,
      alpha: 0.16 + (i % 4) * 0.06,
    }));

    const mustardStems = Array.from({ length: 34 }, (_, i) => ({
      x: (i / 33) * 1.08 - 0.04 + ((i * 17) % 7 - 3) * 0.004,
      heightRatio: 0.24 + ((i * 29) % 19) * 0.013,
      layer: i % 3,
      phase: i * 0.55,
      size: 6 + (i % 4) * 1.8,
      blossoms: 4 + (i % 3),
    }));

    const pollen = Array.from({ length: 22 }, (_, i) => ({
      x: ((i * 61) % 100) / 100,
      y: ((i * 37) % 100) / 100,
      r: 1.4 + (i % 3) * 0.9,
      vx: 0.012 + (i % 4) * 0.005,
      vy: 0.004 + (i % 3) * 0.003,
      phase: i * 0.7,
    }));

    const raindrops = Array.from({ length: 68 }, (_, i) => ({
      x: ((i * 47) % 110) / 100 - 0.05,
      y: ((i * 83) % 100) / 100,
      len: 14 + (i % 5) * 5,
      speed: 0.52 + (i % 6) * 0.08,
      alpha: 0.22 + (i % 4) * 0.09,
    }));

    const ripples = Array.from({ length: 10 }, (_, i) => ({
      x: 0.08 + ((i * 67) % 84) / 100,
      y: 0.55 + ((i * 29) % 38) / 100,
      phase: i * 0.37,
      speed: 0.32 + (i % 3) * 0.08,
    }));

    const petals = Array.from({ length: 28 }, (_, i) => ({
      x: ((i * 59) % 100) / 100,
      y: ((i * 43) % 100) / 100,
      rx: 6 + (i % 4) * 2.2,
      ry: 3.5 + (i % 3) * 1.4,
      speedY: 0.032 + (i % 5) * 0.008,
      swayAmp: 0.025 + (i % 4) * 0.009,
      phase: i * 0.85,
      rotSpeed: (i % 2 === 0 ? 1 : -1) * (0.45 + (i % 4) * 0.16),
      hue: i % 3 === 0 ? '#f43f5e' : i % 3 === 1 ? '#fb7185' : '#fda4af',
    }));

    const stars = Array.from({ length: 58 }, (_, i) => ({
      x: ((i * 71) % 100) / 100,
      y: ((i * 37) % 85) / 100,
      r: 0.7 + (i % 3) * 0.65,
      phase: i * 1.15,
    }));

    const fireflies = Array.from({ length: 24 }, (_, i) => ({
      x: ((i * 53) % 92 + 4) / 100,
      y: ((i * 67) % 84 + 8) / 100,
      r: 2.2 + (i % 3) * 0.9,
      phaseX: i * 1.3,
      phaseY: i * 0.9,
      glowPhase: i * 1.7,
      speed: 0.25 + (i % 5) * 0.07,
      tint: i % 4 === 0 ? '253, 224, 71' : '190, 242, 100',
    }));

    const drawRiver = (t: number) => {
      const grad = ctx.createLinearGradient(0, 0, 0, height);
      grad.addColorStop(0, '#cffafe');
      grad.addColorStop(0.45, '#67e8f9');
      grad.addColorStop(1, '#0891b2');
      ctx.fillStyle = grad;
      ctx.fillRect(0, 0, width, height);

      // Horizontal flowing sun shimmer streaks
      for (const s of shimmers) {
        const px = (((s.x + t * s.speed) % 1.2) - 0.1) * width;
        const py = s.y * height + Math.sin(t * 1.6 + s.y * 8) * 5;
        ctx.fillStyle = `rgba(255, 255, 255, ${s.alpha})`;
        ctx.beginPath();
        ctx.roundRect(px, py, s.w, 3, 2);
        ctx.fill();
      }

      // Layered smooth water waves
      const waveConfigs = [
        { y: 0.24, amp: 12, freq: 0.011, speed: 0.9, color: 'rgba(255, 255, 255, 0.24)' },
        { y: 0.42, amp: 16, freq: 0.009, speed: 1.25, color: 'rgba(14, 165, 233, 0.22)' },
        { y: 0.61, amp: 18, freq: 0.012, speed: 1.55, color: 'rgba(6, 182, 212, 0.28)' },
        { y: 0.78, amp: 15, freq: 0.01, speed: 1.1, color: 'rgba(8, 145, 178, 0.34)' },
        { y: 0.9, amp: 10, freq: 0.014, speed: 1.9, color: 'rgba(255, 255, 255, 0.22)' },
      ];

      for (const w of waveConfigs) {
        ctx.fillStyle = w.color;
        ctx.beginPath();
        ctx.moveTo(0, height);
        for (let x = 0; x <= width + 18; x += 18) {
          const y =
            w.y * height +
            Math.sin(x * w.freq + t * w.speed) * w.amp +
            Math.cos(x * w.freq * 0.6 - t * w.speed * 0.7) * (w.amp * 0.4);
          ctx.lineTo(x, y);
        }
        ctx.lineTo(width, height);
        ctx.closePath();
        ctx.fill();
      }

      // Subtle rising water droplets/bubbles
      for (const b of bubbles) {
        const px = b.x * width + Math.sin(t * 1.1 + b.phase) * 14;
        const py = (((b.y - t * b.speed) % 1) + 1) % 1 * height;
        ctx.strokeStyle = 'rgba(255,255,255,0.48)';
        ctx.lineWidth = 1.2;
        ctx.fillStyle = 'rgba(255,255,255,0.18)';
        ctx.beginPath();
        ctx.arc(px, py, b.r, 0, Math.PI * 2);
        ctx.fill();
        ctx.stroke();
      }
    };

    const drawMustard = (t: number) => {
      // Warm sunlit sky + golden meadow base
      const grad = ctx.createLinearGradient(0, 0, 0, height);
      grad.addColorStop(0, '#fef9c3');
      grad.addColorStop(0.38, '#fef08a');
      grad.addColorStop(0.7, '#d9f99d');
      grad.addColorStop(1, '#65a30d');
      ctx.fillStyle = grad;
      ctx.fillRect(0, 0, width, height);

      // Soft sun glow top-right
      const sunX = width * 0.82;
      const sunY = height * 0.16;
      const sunGlow = ctx.createRadialGradient(sunX, sunY, 8, sunX, sunY, Math.min(width, height) * 0.3);
      sunGlow.addColorStop(0, 'rgba(255, 251, 235, 0.85)');
      sunGlow.addColorStop(0.45, 'rgba(253, 224, 71, 0.35)');
      sunGlow.addColorStop(1, 'rgba(253, 224, 71, 0)');
      ctx.fillStyle = sunGlow;
      ctx.fillRect(0, 0, width, height);

      // Rolling sunlit hills in background
      ctx.fillStyle = 'rgba(132, 204, 22, 0.25)';
      ctx.beginPath();
      ctx.moveTo(0, height);
      for (let x = 0; x <= width + 24; x += 24) {
        const y = height * 0.64 + Math.sin(x * 0.006 + t * 0.25) * 18;
        ctx.lineTo(x, y);
      }
      ctx.lineTo(width, height);
      ctx.closePath();
      ctx.fill();

      ctx.fillStyle = 'rgba(101, 163, 13, 0.26)';
      ctx.beginPath();
      ctx.moveTo(0, height);
      for (let x = 0; x <= width + 24; x += 24) {
        const y = height * 0.74 + Math.cos(x * 0.007 - t * 0.18) * 14;
        ctx.lineTo(x, y);
      }
      ctx.lineTo(width, height);
      ctx.closePath();
      ctx.fill();

      // Swaying mustard (sarso) stems & golden blossoms
      const sorted = [...mustardStems].sort((a, b) => a.layer - b.layer);
      for (const st of sorted) {
        const baseX = st.x * width;
        const baseY = height + 8;
        const stemH = st.heightRatio * height;
        const breeze = Math.sin(t * 1.45 + st.phase + st.x * 5) * (18 + st.layer * 7);
        const topX = baseX + breeze;
        const topY = baseY - stemH;

        ctx.strokeStyle =
          st.layer === 0 ? 'rgba(77, 124, 15, 0.42)' : st.layer === 1 ? 'rgba(63, 98, 18, 0.55)' : 'rgba(54, 83, 20, 0.7)';
        ctx.lineWidth = 2 + st.layer * 0.8;
        ctx.lineCap = 'round';
        ctx.beginPath();
        ctx.moveTo(baseX, baseY);
        ctx.quadraticCurveTo(baseX + breeze * 0.35, baseY - stemH * 0.55, topX, topY);
        ctx.stroke();

        // Leaves along stem
        const leafY = baseY - stemH * 0.48;
        const leafX = baseX + breeze * 0.32;
        ctx.fillStyle = st.layer === 0 ? 'rgba(101, 163, 13, 0.42)' : 'rgba(77, 124, 15, 0.55)';
        ctx.beginPath();
        ctx.ellipse(leafX - 8, leafY, 9, 4, -0.5, 0, Math.PI * 2);
        ctx.fill();
        ctx.beginPath();
        ctx.ellipse(leafX + 8, leafY + 12, 8, 3.5, 0.5, 0, Math.PI * 2);
        ctx.fill();

        // Cluster of bright yellow 4-petal sarso flowers
        for (let b = 0; b < st.blossoms; b++) {
          const ang = (b / st.blossoms) * Math.PI * 2 + t * 0.3;
          const dist = b === 0 ? 0 : st.size * 0.95;
          const fx = topX + Math.cos(ang) * dist;
          const fy = topY + Math.sin(ang) * dist * 0.75 + (b % 2) * 3;
          const pr = st.size * (0.45 + (st.layer * 0.08));

          ctx.fillStyle = b % 2 === 0 ? 'rgba(250, 204, 21, 0.92)' : 'rgba(234, 179, 8, 0.88)';
          for (let p = 0; p < 4; p++) {
            const pa = (p * Math.PI) / 2 + 0.4;
            ctx.beginPath();
            ctx.arc(fx + Math.cos(pa) * pr * 0.65, fy + Math.sin(pa) * pr * 0.65, pr * 0.6, 0, Math.PI * 2);
            ctx.fill();
          }
          ctx.fillStyle = '#ca8a04';
          ctx.beginPath();
          ctx.arc(fx, fy, pr * 0.32, 0, Math.PI * 2);
          ctx.fill();
        }
      }

      // Drifting golden pollen
      for (const p of pollen) {
        const px = (((p.x + t * p.vx) % 1.1) - 0.05) * width;
        const py = (((p.y + Math.sin(t + p.phase) * 0.03 + t * p.vy) % 1) + 1) % 1 * height;
        ctx.fillStyle = 'rgba(254, 240, 138, 0.78)';
        ctx.beginPath();
        ctx.arc(px, py, p.r, 0, Math.PI * 2);
        ctx.fill();
      }
    };

    const drawRain = (t: number) => {
      const grad = ctx.createLinearGradient(0, 0, 0, height);
      grad.addColorStop(0, '#cbd5e1');
      grad.addColorStop(0.5, '#94a3b8');
      grad.addColorStop(1, '#475569');
      ctx.fillStyle = grad;
      ctx.fillRect(0, 0, width, height);

      // Soft drifting mist clouds
      for (let i = 0; i < 4; i++) {
        const cx = (((i * 0.32 + t * 0.015) % 1.35) - 0.18) * width;
        const cy = (0.14 + (i % 2) * 0.1) * height;
        const cr = Math.min(width, height) * (0.2 + (i % 2) * 0.06);
        const cg = ctx.createRadialGradient(cx, cy, 10, cx, cy, cr);
        cg.addColorStop(0, 'rgba(241, 245, 249, 0.32)');
        cg.addColorStop(1, 'rgba(241, 245, 249, 0)');
        ctx.fillStyle = cg;
        ctx.beginPath();
        ctx.arc(cx, cy, cr, 0, Math.PI * 2);
        ctx.fill();
      }

      // Slanted raindrops
      ctx.lineCap = 'round';
      for (const d of raindrops) {
        const progress = (d.y + t * d.speed) % 1.1;
        const py = (progress - 0.05) * height;
        const px = ((d.x + progress * 0.18) % 1.15) * width - width * 0.05;
        ctx.strokeStyle = `rgba(241, 245, 249, ${d.alpha})`;
        ctx.lineWidth = 1.4;
        ctx.beginPath();
        ctx.moveTo(px, py);
        ctx.lineTo(px + d.len * 0.28, py + d.len);
        ctx.stroke();
      }

      // Subtle ripple rings
      for (const rp of ripples) {
        const cycle = (t * rp.speed + rp.phase) % 1;
        const rx = 8 + cycle * 42;
        const ry = rx * 0.36;
        const alpha = (1 - cycle) * 0.38;
        ctx.strokeStyle = `rgba(226, 232, 240, ${alpha})`;
        ctx.lineWidth = 1.3;
        ctx.beginPath();
        ctx.ellipse(rp.x * width, rp.y * height, rx, ry, 0, 0, Math.PI * 2);
        ctx.stroke();
      }
    };

    const drawPetals = (t: number) => {
      const grad = ctx.createLinearGradient(0, 0, width * 0.4, height);
      grad.addColorStop(0, '#fff1f2');
      grad.addColorStop(0.5, '#ffe4e6');
      grad.addColorStop(1, '#fecdd3');
      ctx.fillStyle = grad;
      ctx.fillRect(0, 0, width, height);

      // Soft warm glow orb
      const og = ctx.createRadialGradient(width * 0.2, height * 0.22, 12, width * 0.2, height * 0.22, width * 0.55);
      og.addColorStop(0, 'rgba(255, 255, 255, 0.72)');
      og.addColorStop(1, 'rgba(254, 205, 211, 0)');
      ctx.fillStyle = og;
      ctx.fillRect(0, 0, width, height);

      // Floating rotating rose petals
      for (const p of petals) {
        const py = (((p.y + t * p.speedY) % 1.12) - 0.06) * height;
        const px =
          (((p.x + t * 0.012 + Math.sin(t * 0.9 + p.phase) * p.swayAmp) % 1.1) + 1.1) % 1.1 * width -
          width * 0.05;
        const rot = t * p.rotSpeed + p.phase;
        const scaleY = 0.65 + 0.35 * Math.cos(t * 1.3 + p.phase);

        ctx.save();
        ctx.translate(px, py);
        ctx.rotate(rot);
        ctx.scale(1, scaleY);
        ctx.fillStyle = p.hue;
        ctx.globalAlpha = 0.52;
        ctx.beginPath();
        ctx.moveTo(-p.rx, 0);
        ctx.quadraticCurveTo(-p.rx * 0.2, -p.ry * 1.5, p.rx, 0);
        ctx.quadraticCurveTo(-p.rx * 0.2, p.ry * 1.5, -p.rx, 0);
        ctx.fill();
        ctx.restore();
      }
      ctx.globalAlpha = 1;
    };

    const drawFireflies = (t: number) => {
      const grad = ctx.createLinearGradient(0, 0, 0, height);
      grad.addColorStop(0, '#090f24');
      grad.addColorStop(0.55, '#0f172a');
      grad.addColorStop(1, '#1e293b');
      ctx.fillStyle = grad;
      ctx.fillRect(0, 0, width, height);

      // Subtle moon glow
      const mx = width * 0.78;
      const my = height * 0.16;
      const mg = ctx.createRadialGradient(mx, my, 4, mx, my, Math.min(width, height) * 0.22);
      mg.addColorStop(0, 'rgba(226, 232, 240, 0.26)');
      mg.addColorStop(1, 'rgba(148, 163, 184, 0)');
      ctx.fillStyle = mg;
      ctx.fillRect(0, 0, width, height);

      // Twinkling stars
      for (const s of stars) {
        const twinkle = 0.3 + 0.7 * (0.5 + 0.5 * Math.sin(t * 2.2 + s.phase));
        ctx.fillStyle = `rgba(241, 245, 249, ${twinkle * 0.65})`;
        ctx.beginPath();
        ctx.arc(s.x * width, s.y * height, s.r, 0, Math.PI * 2);
        ctx.fill();
      }

      // Glowing floating fireflies
      for (const f of fireflies) {
        const px = f.x * width + Math.sin(t * f.speed + f.phaseX) * 32;
        const py = f.y * height + Math.cos(t * f.speed * 0.85 + f.phaseY) * 26;
        const pulse = 0.35 + 0.65 * (0.5 + 0.5 * Math.sin(t * 2.4 + f.glowPhase));
        const haloR = f.r * (6.5 + pulse * 4);

        const fg = ctx.createRadialGradient(px, py, 0.5, px, py, haloR);
        fg.addColorStop(0, `rgba(${f.tint}, ${0.85 * pulse})`);
        fg.addColorStop(0.35, `rgba(${f.tint}, ${0.32 * pulse})`);
        fg.addColorStop(1, `rgba(${f.tint}, 0)`);
        ctx.fillStyle = fg;
        ctx.beginPath();
        ctx.arc(px, py, haloR, 0, Math.PI * 2);
        ctx.fill();

        ctx.fillStyle = `rgba(255, 255, 240, ${0.7 + 0.3 * pulse})`;
        ctx.beginPath();
        ctx.arc(px, py, f.r * 0.65, 0, Math.PI * 2);
        ctx.fill();
      }
    };

    const renderFrame = (now: number) => {
      const t = prefersReduced ? 0 : (now - startTime) / 1000;
      ctx.clearRect(0, 0, width, height);

      switch (animation) {
        case 'river':
          drawRiver(t);
          break;
        case 'mustard':
          drawMustard(t);
          break;
        case 'rain':
          drawRain(t);
          break;
        case 'petals':
          drawPetals(t);
          break;
        case 'fireflies':
          drawFireflies(t);
          break;
      }

      if (!prefersReduced) {
        rafId = window.requestAnimationFrame(renderFrame);
      }
    };

    rafId = window.requestAnimationFrame(renderFrame);

    return () => {
      window.removeEventListener('resize', resize);
      if (rafId) window.cancelAnimationFrame(rafId);
    };
  }, [animation]);

  return (
    <canvas
      ref={canvasRef}
      aria-hidden="true"
      className="pointer-events-none fixed inset-0 z-0 h-full w-full"
    />
  );
}
