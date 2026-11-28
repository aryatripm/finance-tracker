/** @type {import('next').NextConfig} */
const remotePatterns = [
  new URL("http://localhost:3001/api/v1/files/preview/**"),
];

if (process.env.NEXT_PUBLIC_BACKEND_API_URL) {
  try {
    const backendUrl = new URL(process.env.NEXT_PUBLIC_BACKEND_API_URL);
    remotePatterns.push(new URL(`${backendUrl.origin}/api/v1/files/preview/**`));
  } catch {
    // Ignore invalid URL during config evaluation
  }
}

const nextConfig = {
  devIndicators: false,
  images: {
    remotePatterns,
  },
};

export default nextConfig;
