import type { NextConfig } from "next";
import withPWA from "@ducanh2912/next-pwa";

// App-shell PWA, conservative by design: static assets/fonts/images may be
// cached, but API responses, RSC payloads and pages (which can contain member
// financial data) are NetworkOnly so stale balances are never served.
const networkOnly = (cacheName: string, urlPattern: unknown) => ({
  urlPattern,
  handler: "NetworkOnly" as const,
  options: { cacheName },
});

const pwaConfig = withPWA({
  dest: "public",
  disable: false,
  register: true,
  scope: "/",
  sw: "sw.js",
  extendDefaultRuntimeCaching: true,
  workboxOptions: {
    runtimeCaching: [
      networkOnly(
        "apis",
        ({ sameOrigin, url }: { sameOrigin: boolean; url: URL }) =>
          sameOrigin && url.pathname.startsWith("/api/")
      ),
      networkOnly("next-data", /\/_next\/data\/.+\/.+\.json$/i),
      networkOnly(
        "pages-rsc-prefetch",
        ({ request, sameOrigin, url }: { request: Request; sameOrigin: boolean; url: URL }) =>
          request.headers.get("RSC") === "1" &&
          request.headers.get("Next-Router-Prefetch") === "1" &&
          sameOrigin &&
          !url.pathname.startsWith("/api/")
      ),
      networkOnly(
        "pages-rsc",
        ({ request, sameOrigin, url }: { request: Request; sameOrigin: boolean; url: URL }) =>
          request.headers.get("RSC") === "1" && sameOrigin && !url.pathname.startsWith("/api/")
      ),
      networkOnly(
        "pages",
        ({ sameOrigin, url }: { sameOrigin: boolean; url: URL }) =>
          sameOrigin && !url.pathname.startsWith("/api/")
      ),
      networkOnly("static-data-assets", /\.(?:json|xml|csv)$/i),
      // eslint-disable-next-line @typescript-eslint/no-explicit-any
    ] as any,
  },
});

const nextConfig: NextConfig = {
  typescript: {
    ignoreBuildErrors: true,
  },
  reactStrictMode: false,
  webpack: (config, { dev }) => {
    if (dev) {
      config.watchOptions = {
        ignored: ['**/*'],
      };
    }
    return config;
  },
  eslint: {
    ignoreDuringBuilds: true,
  },
};

export default pwaConfig(nextConfig);
