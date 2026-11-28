/**
 * Converts bytes to a human-readable format (KB, MB, GB, TB).
 */
export function formatBytes(bytes: number): string {
  if (bytes === 0) return "0 B";

  const units = ["B", "KB", "MB", "GB", "TB"];
  const k = 1024;
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  const value = bytes / Math.pow(k, i);

  return `${value.toFixed(i === 0 ? 0 : 1)} ${units[i]}`;
}

/**
 * Formats an ISO date-time string to HH:mm format.
 */
export function formatTime(isoString: string): string {
  const date = new Date(isoString);
  return date.toLocaleTimeString("en-US", {
    hour: "2-digit",
    minute: "2-digit",
    hour12: false,
  });
}

/**
 * Returns a Tailwind CSS text color class based on resource usage severity.
 * - Green: < 60%
 * - Yellow/Amber: 60% - 80%
 * - Red: > 80%
 */
export function getSeverityColor(percent: number): string {
  if (percent >= 80) return "text-destructive";
  if (percent >= 60) return "text-warning";
  return "text-success";
}

/**
 * Returns a Tailwind CSS background color class for progress bars based on severity.
 */
export function getSeverityBgColor(percent: number): string {
  if (percent >= 80) return "bg-destructive";
  if (percent >= 60) return "bg-warning";
  return "bg-success";
}

/**
 * Formats bytes per second for network throughput display.
 */
export function formatBytesPerSec(bytes: number): string {
  return `${formatBytes(bytes)}/s`;
}
