import { jwtDecode } from "jwt-decode";

export function decodeToken<T>(token: string): T {
  return jwtDecode<T>(token);
}

export function getTokenExpiryTime(token: string): number {
  const decoded = decodeToken<{ exp: number }>(token);
  return decoded.exp;
}

export function isTokenExpired(token: string): boolean {
  try {
    const exp = getTokenExpiryTime(token);
    if (!exp) return true;

    const now = new Date().getTime() / 1000;

    return exp < now;
  } catch (error) {
    return true;
  }
}
