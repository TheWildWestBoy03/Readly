import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig({
 base: "/",
 plugins: [react()],
 preview: {
  port: 5173,
  strictPort: true,
 },
 server: {
  port: 5173,
  strictPort: true,
  proxy: { "/api": { target: "http://api-gateway:8000", changeOrigin: true, }, },
  host: true,
  origin: "http://0.0.0.0:5173",
 },
});