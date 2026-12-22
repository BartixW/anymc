import { defineConfig } from "vite";
import { nitro } from "nitro/vite";
import { solidStart } from "@solidjs/start/config";
import tailwindcss from "@tailwindcss/vite";
import fs from "node:fs";
import path from "node:path";

const rawBase = process.env.VITE_BASE || "/";
const base = rawBase.endsWith("/") ? rawBase : `${rawBase}/`;
const routePrefix = base === "/" ? "" : base.slice(0, -1);

export default defineConfig({
  base,
  plugins: [
    solidStart(),
    tailwindcss(),
    nitro(),
    {
      name: "flatten-static-base",
      closeBundle() {
        if (routePrefix) {
          const publicDir = path.resolve(".output/public");
          const targetDir = path.join(publicDir, routePrefix);
          if (fs.existsSync(targetDir)) {
            const moveRecursive = (dir, rel = "") => {
              const items = fs.readdirSync(dir, { withFileTypes: true });
              for (const item of items) {
                const src = path.join(dir, item.name);
                const destRel = path.join(rel, item.name);
                const dest = path.join(publicDir, destRel);
                if (item.isDirectory()) {
                  fs.mkdirSync(dest, { recursive: true });
                  moveRecursive(src, destRel);
                } else {
                  fs.mkdirSync(path.dirname(dest), { recursive: true });
                  fs.copyFileSync(src, dest);
                }
              }
            };
            moveRecursive(targetDir);
            fs.rmSync(targetDir, { recursive: true, force: true });
            console.log(`[flatten-static-base] Flattened ${routePrefix} into root of .output/public`);
          }
        }
      }
    }
  ],
  nitro: {
    prerender: {
      crawlLinks: true,
      routes: [`${routePrefix}/`, `${routePrefix}/download`, `${routePrefix}/pl`, `${routePrefix}/pl/download`],
      failOnError: true,
    },
  },
  server: {
    allowedHosts: true
  }
});
