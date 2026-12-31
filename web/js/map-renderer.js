import { DISTRICT_VENUES, formatPlatformBadge } from "./world-data.js";

const WORLD_MIN_X = -48;
const WORLD_MAX_X = 40;
const WORLD_MIN_Z = -40;
const WORLD_MAX_Z = 34;

export class ModaMapRenderer {
  constructor(canvas, callbacks = {}) {
    this.canvas = canvas;
    this.ctx = canvas.getContext("2d");
    this.callbacks = callbacks;

    this.width = 390;
    this.height = 600;
    this.dpr = Math.min(window.devicePixelRatio || 1, 2);

    // Camera state (world coordinates)
    this.camX = 0;
    this.camZ = 2;
    this.zoom = 8.2; // pixels per world unit
    this.minZoom = 4.6;
    this.maxZoom = 18;
    this.followLocal = true;

    // Entities
    this.localPlayer = {
      userId: "",
      penName: "Yazar",
      posX: 0,
      posZ: 2.8,
      targetX: 0,
      targetZ: 2.8,
      facing: 0,
      skinTone: "#E8BFA0",
      outfitColor: "#2F6E7E",
      glassesOn: false,
      seatedTyping: false,
      spouseName: "",
      platform: "WEB"
    };
    this.remotePlayers = [];
    this.selectedVenueId = null;

    // Pointer / gesture state
    this.pointers = new Map();
    this.dragMoved = false;
    this.lastPinchDist = null;
    this.downPos = null;
    this.lastTime = performance.now();
    this.elapsed = 0;
    this.rafId = null;

    // Ambient decorative trees
    this.trees = [
      [-12, 10], [-14, 16], [-23, 10], [-25, 17], [-32, 12], [-33, 17],
      [-9, -11], [-22, -9], [-32, -9], [10, -10], [22, -8], [35, -10],
      [10, 10], [11, 16], [23, 17], [34, 17], [-14, -24], [12, -24],
      [-32, -25], [31, -26], [-8, 17], [7, 17]
    ];

    this.resizeObserver = new ResizeObserver(() => this.resize());
    this.resizeObserver.observe(canvas.parentElement || canvas);
    this.resize();
    this.bindEvents();
    this.startLoop();
  }

  resize() {
    const parent = this.canvas.parentElement || document.body;
    const rect = parent.getBoundingClientRect();
    this.width = Math.max(240, rect.width);
    this.height = Math.max(240, rect.height);
    this.dpr = Math.min(window.devicePixelRatio || 1, 2);
    this.canvas.width = Math.round(this.width * this.dpr);
    this.canvas.height = Math.round(this.height * this.dpr);
    this.canvas.style.width = `${this.width}px`;
    this.canvas.style.height = `${this.height}px`;
  }

  worldToScreen(wx, wz) {
    return {
      x: (wx - this.camX) * this.zoom + this.width * 0.5,
      y: (wz - this.camZ) * this.zoom + this.height * 0.5
    };
  }

  screenToWorld(sx, sy) {
    return {
      x: (sx - this.width * 0.5) / this.zoom + this.camX,
      z: (sy - this.height * 0.5) / this.zoom + this.camZ
    };
  }

  setLocalPlayer(patch) {
    Object.assign(this.localPlayer, patch);
  }

  setRemotePlayers(players) {
    this.remotePlayers = Array.isArray(players) ? players : [];
  }

  setZoom(nextZoom) {
    this.zoom = Math.max(this.minZoom, Math.min(this.maxZoom, nextZoom));
  }

  recenter() {
    this.followLocal = true;
    this.camX = this.localPlayer.posX;
    this.camZ = this.localPlayer.posZ;
  }

  walkTo(x, z, immediate = false) {
    const clampedX = Math.max(WORLD_MIN_X + 2, Math.min(WORLD_MAX_X - 2, x));
    const clampedZ = Math.max(WORLD_MIN_Z + 2, Math.min(WORLD_MAX_Z - 6, z));
    this.localPlayer.targetX = clampedX;
    this.localPlayer.targetZ = clampedZ;
    if (immediate) {
      this.localPlayer.posX = clampedX;
      this.localPlayer.posZ = clampedZ;
      this.camX = clampedX;
      this.camZ = clampedZ;
      this.followLocal = true;
    }
    this.callbacks.onMoveIntent?.(clampedX, clampedZ);
  }

  bindEvents() {
    this.canvas.addEventListener("pointerdown", (e) => {
      this.canvas.setPointerCapture(e.pointerId);
      const rect = this.canvas.getBoundingClientRect();
      const sx = e.clientX - rect.left;
      const sy = e.clientY - rect.top;
      this.pointers.set(e.pointerId, { x: sx, y: sy });
      if (this.pointers.size === 1) {
        this.dragMoved = false;
        this.downPos = { x: sx, y: sy, camX: this.camX, camZ: this.camZ };
      } else if (this.pointers.size === 2) {
        const pts = [...this.pointers.values()];
        this.lastPinchDist = Math.hypot(pts[1].x - pts[0].x, pts[1].y - pts[0].y);
        this.dragMoved = true;
      }
    });

    this.canvas.addEventListener("pointermove", (e) => {
      if (!this.pointers.has(e.pointerId)) return;
      const rect = this.canvas.getBoundingClientRect();
      const sx = e.clientX - rect.left;
      const sy = e.clientY - rect.top;
      const prev = this.pointers.get(e.pointerId);
      this.pointers.set(e.pointerId, { x: sx, y: sy });

      if (this.pointers.size === 2) {
        const pts = [...this.pointers.values()];
        const dist = Math.hypot(pts[1].x - pts[0].x, pts[1].y - pts[0].y);
        if (this.lastPinchDist && this.lastPinchDist > 10) {
          this.setZoom(this.zoom * (dist / this.lastPinchDist));
        }
        this.lastPinchDist = dist;
        return;
      }

      if (this.downPos) {
        const dx = sx - this.downPos.x;
        const dy = sy - this.downPos.y;
        if (Math.hypot(dx, dy) > 8) {
          this.dragMoved = true;
          this.followLocal = false;
          this.camX = Math.max(WORLD_MIN_X, Math.min(WORLD_MAX_X, this.downPos.camX - dx / this.zoom));
          this.camZ = Math.max(WORLD_MIN_Z, Math.min(WORLD_MAX_Z, this.downPos.camZ - dy / this.zoom));
        }
      }
      if (prev) {
        prev.x = sx;
        prev.y = sy;
      }
    });

    const handleUp = (e) => {
      if (!this.pointers.has(e.pointerId)) return;
      const rect = this.canvas.getBoundingClientRect();
      const sx = e.clientX - rect.left;
      const sy = e.clientY - rect.top;
      this.pointers.delete(e.pointerId);
      if (this.pointers.size < 2) this.lastPinchDist = null;

      if (!this.dragMoved && this.pointers.size === 0) {
        this.handleTap(sx, sy);
      }
      if (this.pointers.size === 0) this.downPos = null;
    };

    this.canvas.addEventListener("pointerup", handleUp);
    this.canvas.addEventListener("pointercancel", handleUp);
    this.canvas.addEventListener(
      "wheel",
      (e) => {
        e.preventDefault();
        const factor = e.deltaY < 0 ? 1.12 : 0.89;
        this.setZoom(this.zoom * factor);
      },
      { passive: false }
    );
  }

  handleTap(sx, sy) {
    // 1. Check remote players first
    for (const p of this.remotePlayers) {
      if (p.userId === this.localPlayer.userId) continue;
      const sp = this.worldToScreen(p.posX, p.posZ);
      if (Math.hypot(sx - sp.x, sy - sp.y) <= 24) {
        this.callbacks.onSelectPlayer?.(p);
        return;
      }
    }

    // 2. Check venues
    const w = this.screenToWorld(sx, sy);
    for (const v of DISTRICT_VENUES) {
      if (
        Math.abs(w.x - v.x) <= v.w * 0.55 + 1.0 &&
        Math.abs(w.z - v.z) <= v.d * 0.55 + 1.0
      ) {
        this.selectedVenueId = v.id;
        this.walkTo(v.x, v.z + v.d * 0.5 + 1.2);
        this.callbacks.onSelectVenue?.(v);
        return;
      }
    }

    // 3. Otherwise walk to tapped ground point
    this.selectedVenueId = null;
    this.followLocal = true;
    this.walkTo(w.x, w.z);
  }

  startLoop() {
    const tick = (now) => {
      const dt = Math.min(0.05, (now - this.lastTime) / 1000);
      this.lastTime = now;
      this.elapsed += dt;
      this.update(dt);
      this.draw();
      this.rafId = requestAnimationFrame(tick);
    };
    this.rafId = requestAnimationFrame(tick);
  }

  destroy() {
    if (this.rafId) cancelAnimationFrame(this.rafId);
    this.resizeObserver.disconnect();
  }

  update(dt) {
    const lp = this.localPlayer;
    const dx = lp.targetX - lp.posX;
    const dz = lp.targetZ - lp.posZ;
    const dist = Math.hypot(dx, dz);
    if (dist > 0.12) {
      const speed = 10.5;
      const step = Math.min(dist, speed * dt);
      lp.posX += (dx / dist) * step;
      lp.posZ += (dz / dist) * step;
      lp.facing = Math.atan2(dx, dz);
      this.callbacks.onPositionStep?.(lp.posX, lp.posZ, lp.facing, true);
    } else if (dist > 0) {
      lp.posX = lp.targetX;
      lp.posZ = lp.targetZ;
      this.callbacks.onPositionStep?.(lp.posX, lp.posZ, lp.facing, false);
    }

    if (this.followLocal) {
      this.camX += (lp.posX - this.camX) * Math.min(1, dt * 5);
      this.camZ += (lp.posZ - this.camZ) * Math.min(1, dt * 5);
    }
  }

  draw() {
    const ctx = this.ctx;
    ctx.save();
    ctx.scale(this.dpr, this.dpr);

    // Background parchment land
    ctx.fillStyle = "#EAE0CC";
    ctx.fillRect(0, 0, this.width, this.height);

    // Transform to world space for terrain, sea, roads, buildings
    ctx.save();
    ctx.translate(this.width * 0.5, this.height * 0.5);
    ctx.scale(this.zoom, this.zoom);
    ctx.translate(-this.camX, -this.camZ);

    this.drawGroundAndDistricts(ctx);
    this.drawMarmaraSea(ctx);
    this.drawRoadsAndTram(ctx);
    this.drawTrees(ctx);
    this.drawVenues(ctx);
    this.drawFerries(ctx);
    this.drawTram(ctx);
    this.drawGalataBeacon(ctx);

    ctx.restore();

    // Draw players & crisp UI badges in screen space so text stays sharp at any zoom
    this.drawPlayerMarkers(ctx);

    ctx.restore();
  }

  drawGroundAndDistricts(ctx) {
    // Subtle neighborhood contour zones
    ctx.fillStyle = "#E4D7BE";
    ctx.fillRect(-52, -44, 104, 65);

    // Sahil Parkı grassy terrace
    ctx.fillStyle = "#C9D8BE";
    this.roundRect(ctx, -36, 8, 23, 10.5, 2.2);
    ctx.fill();

    // Home lot courtyard
    ctx.fillStyle = "#DFD0B5";
    ctx.strokeStyle = "#C8B899";
    ctx.lineWidth = 0.25;
    this.roundRect(ctx, -8.5, -7, 17, 14, 1.5);
    ctx.fill();
    ctx.stroke();

    // Cobblestone Moda Meydanı plaza
    ctx.fillStyle = "#DDD1BB";
    ctx.beginPath();
    ctx.arc(0, 12.2, 6.2, 0, Math.PI * 2);
    ctx.fill();
    ctx.strokeStyle = "#C4B59A";
    ctx.lineWidth = 0.22;
    ctx.stroke();

    // Cağaloğlu publishing quarter tint
    ctx.fillStyle = "rgba(110, 59, 51, 0.06)";
    this.roundRect(ctx, -44, -37, 29, 28, 2.5);
    ctx.fill();

    // Karaköy / Beşiktaş upper district tint
    ctx.fillStyle = "rgba(47, 110, 126, 0.06)";
    this.roundRect(ctx, 13, -37, 24, 28, 2.5);
    ctx.fill();
  }

  drawMarmaraSea(ctx) {
    const seaTop = 18.8;
    const seaGrad = ctx.createLinearGradient(0, seaTop, 0, 42);
    seaGrad.addColorStop(0, "#4B8F9E");
    seaGrad.addColorStop(0.28, "#2F6E7E");
    seaGrad.addColorStop(1, "#1D4655");
    ctx.fillStyle = seaGrad;
    ctx.fillRect(-65, seaTop, 130, 30);

    // Coastal promenade stone wall
    ctx.fillStyle = "#CBBCA0";
    ctx.fillRect(-65, seaTop - 1.1, 130, 1.3);
    ctx.fillStyle = "#F4ECE0";
    ctx.fillRect(-65, seaTop, 130, 0.25);

    // Animated sea waves
    ctx.strokeStyle = "rgba(255, 250, 240, 0.28)";
    ctx.lineWidth = 0.22;
    for (let row = 0; row < 5; row++) {
      const z = seaTop + 2.2 + row * 2.8;
      const offset = Math.sin(this.elapsed * 0.9 + row * 1.4) * 2.4;
      for (let x = -52; x <= 44; x += 9.5) {
        ctx.beginPath();
        ctx.moveTo(x + offset, z);
        ctx.quadraticCurveTo(x + offset + 2, z - 0.55, x + offset + 4, z);
        ctx.stroke();
      }
    }
  }

  drawRoadsAndTram(ctx) {
    ctx.lineCap = "round";
    ctx.lineJoin = "round";

    // Main horizontal boulevard (Bahariye / Moda Ave)
    ctx.strokeStyle = "#CFC4B0";
    ctx.lineWidth = 3.2;
    ctx.beginPath();
    ctx.moveTo(-45, -8.5);
    ctx.lineTo(36, -8.5);
    ctx.moveTo(-44, 7.5);
    ctx.lineTo(35, 7.5);
    ctx.stroke();

    // Vertical avenues
    ctx.beginPath();
    ctx.moveTo(-10.5, -36);
    ctx.lineTo(-10.5, 18.2);
    ctx.moveTo(10.5, -36);
    ctx.lineTo(10.5, 18.2);
    ctx.moveTo(0, 7.5);
    ctx.lineTo(0, 20.0);
    ctx.stroke();

    // Dashed centerline
    ctx.strokeStyle = "rgba(255, 252, 242, 0.65)";
    ctx.lineWidth = 0.22;
    ctx.setLineDash([1.2, 1.4]);
    ctx.beginPath();
    ctx.moveTo(-45, -8.5);
    ctx.lineTo(36, -8.5);
    ctx.moveTo(-44, 7.5);
    ctx.lineTo(35, 7.5);
    ctx.stroke();
    ctx.setLineDash([]);

    // Nostalgic Kadıköy-Moda Tram tracks
    ctx.strokeStyle = "#6B5F54";
    ctx.lineWidth = 0.14;
    ctx.beginPath();
    ctx.moveTo(-38, -8.0);
    ctx.lineTo(32, -8.0);
    ctx.moveTo(-38, -9.0);
    ctx.lineTo(32, -9.0);
    ctx.stroke();
  }

  drawTrees(ctx) {
    for (let i = 0; i < this.trees.length; i++) {
      const [x, z] = this.trees[i];
      const sway = Math.sin(this.elapsed * 1.1 + i) * 0.1;
      ctx.fillStyle = "rgba(27, 42, 56, 0.12)";
      ctx.beginPath();
      ctx.arc(x + 0.35, z + 0.4, 1.25, 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = i % 2 === 0 ? "#577A64" : "#6B8E6E";
      ctx.beginPath();
      ctx.arc(x + sway, z, 1.15, 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = "rgba(255, 248, 224, 0.18)";
      ctx.beginPath();
      ctx.arc(x - 0.3 + sway, z - 0.3, 0.45, 0, Math.PI * 2);
      ctx.fill();
    }
  }

  drawVenues(ctx) {
    for (const v of DISTRICT_VENUES) {
      const x = v.x - v.w * 0.5;
      const z = v.z - v.d * 0.5;
      const isSelected = this.selectedVenueId === v.id;

      // Ground shadow
      ctx.fillStyle = "rgba(27, 42, 56, 0.16)";
      this.roundRect(ctx, x + 0.45, z + 0.55, v.w, v.d, 0.9);
      ctx.fill();

      // Pier boardwalk slats
      if (v.id === "PIER") {
        ctx.fillStyle = "#9C734B";
        this.roundRect(ctx, x, z, v.w, v.d, 0.6);
        ctx.fill();
        ctx.strokeStyle = "#6E4E31";
        ctx.lineWidth = 0.2;
        for (let sy = z + 0.9; sy < z + v.d; sy += 0.9) {
          ctx.beginPath();
          ctx.moveTo(x + 0.2, sy);
          ctx.lineTo(x + v.w - 0.2, sy);
          ctx.stroke();
        }
        continue;
      }

      // Building walls base
      ctx.fillStyle = v.wallHex;
      this.roundRect(ctx, x, z, v.w, v.d, 0.8);
      ctx.fill();

      // Terracotta / themed roof
      const inset = 0.48;
      ctx.fillStyle = v.roofHex;
      this.roundRect(ctx, x + inset, z + inset, v.w - inset * 2, v.d - inset * 2, 0.6);
      ctx.fill();

      // Roof ridge highlight
      ctx.strokeStyle = "rgba(255, 248, 232, 0.32)";
      ctx.lineWidth = 0.25;
      ctx.beginPath();
      ctx.moveTo(x + 1.0, v.z);
      ctx.lineTo(x + v.w - 1.0, v.z);
      ctx.stroke();

      // Selection halo or publisher gold border
      if (isSelected) {
        ctx.strokeStyle = "#E5B96B";
        ctx.lineWidth = 0.55;
        this.roundRect(ctx, x - 0.45, z - 0.45, v.w + 0.9, v.d + 0.9, 1.1);
        ctx.stroke();
      } else if (v.isPublisher) {
        ctx.strokeStyle = "#C99A4E";
        ctx.lineWidth = 0.32;
        this.roundRect(ctx, x + 0.2, z + 0.2, v.w - 0.4, v.d - 0.4, 0.7);
        ctx.stroke();
      }

      // Small door marker facing street
      ctx.fillStyle = "#1B2A38";
      ctx.fillRect(v.x - 0.55, z + v.d - 0.3, 1.1, 0.38);
    }
  }

  drawFerries(ctx) {
    const ferries = [
      { dir: 1, speed: 3.1, z: 24.5, phase: 0 },
      { dir: -1, speed: 2.6, z: 29.2, phase: 38 }
    ];
    for (const f of ferries) {
      const span = 88;
      let x = ((this.elapsed * f.speed + f.phase) % span) - 44;
      if (f.dir < 0) x = -x;

      // Wake trail
      ctx.strokeStyle = "rgba(255, 255, 255, 0.35)";
      ctx.lineWidth = 0.35;
      ctx.beginPath();
      ctx.moveTo(x - f.dir * 3.5, f.z);
      ctx.lineTo(x - f.dir * 9.5, f.z);
      ctx.stroke();

      // Hull
      ctx.fillStyle = "#FBF6EC";
      this.roundRect(ctx, x - 3.2, f.z - 0.95, 6.4, 1.9, 0.9);
      ctx.fill();
      ctx.strokeStyle = "#1B2A38";
      ctx.lineWidth = 0.16;
      ctx.stroke();

      // Yellow funnel
      ctx.fillStyle = "#C99A4E";
      ctx.fillRect(x - 0.45, f.z - 0.45, 0.9, 0.9);
    }
  }

  drawTram(ctx) {
    const span = 70;
    const x = ((this.elapsed * 4.2) % span) - 38;
    const z = -8.5;

    ctx.fillStyle = "#A84A35";
    this.roundRect(ctx, x - 2.1, z - 0.85, 4.2, 1.7, 0.4);
    ctx.fill();
    ctx.fillStyle = "#FBF6EC";
    ctx.fillRect(x - 1.5, z - 0.48, 3.0, 0.96);
    ctx.strokeStyle = "#1B2A38";
    ctx.lineWidth = 0.15;
    this.roundRect(ctx, x - 2.1, z - 0.85, 4.2, 1.7, 0.4);
    ctx.stroke();
  }

  drawGalataBeacon(ctx) {
    const gx = 0;
    const gz = -34.5;
    ctx.fillStyle = "rgba(27, 42, 56, 0.18)";
    ctx.beginPath();
    ctx.arc(gx + 0.4, gz + 0.4, 2.4, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = "#DFD3BC";
    ctx.beginPath();
    ctx.arc(gx, gz, 2.2, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = "#2F4E68";
    ctx.beginPath();
    ctx.arc(gx, gz, 1.35, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = "#C99A4E";
    ctx.beginPath();
    ctx.arc(gx, gz, 0.38, 0, Math.PI * 2);
    ctx.fill();
  }

  drawPlayerMarkers(ctx) {
    // 1. Venue labels (sharp crisp typography)
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";
    for (const v of DISTRICT_VENUES) {
      const sp = this.worldToScreen(v.x, v.z);
      if (sp.x < -80 || sp.x > this.width + 80 || sp.y < -40 || sp.y > this.height + 40) continue;

      if (v.isPublisher) {
        this.drawTagPill(ctx, sp.x, sp.y - 2, `✦ ${v.title}`, "#1B2A38", "#FBF6EC", "#C99A4E");
      } else if (this.zoom >= 5.5 || v.id === "HOME" || v.id === "PIER") {
        this.drawTagPill(ctx, sp.x, sp.y - 1, v.title, "rgba(255,253,248,0.92)", "#1B2A38", "#DFD3BC");
      }
    }

    // Galata Tower caption
    const gp = this.worldToScreen(0, -34.5);
    this.drawTagPill(ctx, gp.x, gp.y - 22, "Galata Kulesi", "rgba(27,42,56,0.88)", "#C99A4E", "#C99A4E");

    // 2. Remote players (APK + WEB + iOS)
    for (const p of this.remotePlayers) {
      if (p.userId === this.localPlayer.userId) continue;
      this.drawAvatar(ctx, p, false);
    }

    // 3. Local player (always on top)
    this.drawAvatar(ctx, this.localPlayer, true);
  }

  drawAvatar(ctx, p, isLocal) {
    const sp = this.worldToScreen(p.posX, p.posZ);
    const pulse = isLocal ? 1 + Math.sin(this.elapsed * 3.4) * 0.08 : 1;
    const badge = formatPlatformBadge(p.platform);

    // Beacon ring
    ctx.beginPath();
    ctx.arc(sp.x, sp.y, (isLocal ? 18 : 14) * pulse, 0, Math.PI * 2);
    ctx.fillStyle = isLocal
      ? "rgba(201, 154, 78, 0.24)"
      : badge.label === "APK"
      ? "rgba(79, 111, 97, 0.22)"
      : "rgba(47, 110, 126, 0.22)";
    ctx.fill();

    // Facing pointer for local player
    if (isLocal) {
      const fx = Math.sin(p.facing || 0) * 18;
      const fy = Math.cos(p.facing || 0) * 18;
      ctx.beginPath();
      ctx.arc(sp.x + fx, sp.y + fy, 3.2, 0, Math.PI * 2);
      ctx.fillStyle = "#C99A4E";
      ctx.fill();
    }

    // Body circle
    ctx.beginPath();
    ctx.arc(sp.x, sp.y, isLocal ? 11 : 9.5, 0, Math.PI * 2);
    ctx.fillStyle = p.outfitColor || "#2F6E7E";
    ctx.fill();
    ctx.lineWidth = isLocal ? 2.5 : 1.8;
    ctx.strokeStyle = isLocal ? "#C99A4E" : "#FBF6EC";
    ctx.stroke();

    // Head
    ctx.beginPath();
    ctx.arc(sp.x, sp.y - 2, isLocal ? 5.2 : 4.4, 0, Math.PI * 2);
    ctx.fillStyle = p.skinTone || "#E8BFA0";
    ctx.fill();

    // Name + Platform badge pill above avatar
    const nameText = `${p.penName || "Yazar"}${p.spouseName ? " ♥" : ""}`;
    const typingDot = p.seatedTyping ? " ✎" : "";
    const pillBg = isLocal
      ? "#1B2A38"
      : badge.label === "APK"
      ? "#4F6F61"
      : badge.label === "iOS"
      ? "#3B4A6B"
      : "#2F6E7E";

    this.drawPlayerBadge(
      ctx,
      sp.x,
      sp.y - (isLocal ? 24 : 21),
      nameText + typingDot,
      badge.label,
      pillBg
    );
  }

  drawPlayerBadge(ctx, x, y, name, platformLabel, accentBg) {
    ctx.font = "600 10px -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif";
    const nameW = ctx.measureText(name).width;
    ctx.font = "700 8px -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif";
    const badgeW = ctx.measureText(platformLabel).width + 8;
    const totalW = nameW + badgeW + 14;
    const h = 18;
    const left = x - totalW * 0.5;
    const top = y - h * 0.5;

    ctx.fillStyle = "rgba(255, 253, 248, 0.96)";
    ctx.strokeStyle = accentBg;
    ctx.lineWidth = 1.2;
    this.roundRect(ctx, left, top, totalW, h, 9);
    ctx.fill();
    ctx.stroke();

    // Platform mini chip
    ctx.fillStyle = accentBg;
    this.roundRect(ctx, left + 3, top + 3, badgeW, h - 6, 6);
    ctx.fill();

    ctx.fillStyle = "#FBF6EC";
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";
    ctx.fillText(platformLabel, left + 3 + badgeW * 0.5, y + 0.3);

    // Name
    ctx.font = "600 10px -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif";
    ctx.fillStyle = "#1B2A38";
    ctx.textAlign = "left";
    ctx.fillText(name, left + 3 + badgeW + 4, y + 0.4);
  }

  drawTagPill(ctx, x, y, text, bg, fg, border) {
    ctx.font = "600 9.5px -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif";
    const w = ctx.measureText(text).width + 12;
    const h = 16;
    ctx.fillStyle = bg;
    ctx.strokeStyle = border;
    ctx.lineWidth = 0.9;
    this.roundRect(ctx, x - w * 0.5, y - h * 0.5, w, h, 8);
    ctx.fill();
    ctx.stroke();

    ctx.fillStyle = fg;
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";
    ctx.fillText(text, x, y + 0.4);
  }

  roundRect(ctx, x, y, w, h, r) {
    const rad = Math.min(r, w * 0.5, h * 0.5);
    ctx.beginPath();
    ctx.moveTo(x + rad, y);
    ctx.lineTo(x + w - rad, y);
    ctx.quadraticCurveTo(x + w, y, x + w, y + rad);
    ctx.lineTo(x + w, y + h - rad);
    ctx.quadraticCurveTo(x + w, y + h, x + w - rad, y + h);
    ctx.lineTo(x + rad, y + h);
    ctx.quadraticCurveTo(x, y + h, x, y + h - rad);
    ctx.lineTo(x, y + rad);
    ctx.quadraticCurveTo(x, y, x + rad, y);
    ctx.closePath();
  }
}
