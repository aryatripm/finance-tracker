export type QueryParamValue = string | number | boolean | undefined | null;

/**
 * Builds a clean URL query string from a parameters record.
 * Automatically excludes parameters that are undefined, null, or empty string.
 *
 * @example
 * buildQueryString({ page: 0, size: 10, filter: undefined }) // "?page=0&size=10"
 * buildQueryString({}) // ""
 */
export function buildQueryString(
  params?: Record<string, QueryParamValue>,
): string {
  if (!params) return "";

  const searchParams = new URLSearchParams();

  for (const [key, value] of Object.entries(params)) {
    if (value !== undefined && value !== null && value !== "") {
      searchParams.append(key, String(value));
    }
  }

  const qs = searchParams.toString();
  return qs ? `?${qs}` : "";
}
