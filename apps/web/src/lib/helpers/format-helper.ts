export function idrFormatter() {
  return new Intl.NumberFormat("id-ID", {
    style: "currency",
    currency: "IDR",
  });
}

export function getTimeAgo(date: string) {
  const now = new Date();
  const past = new Date(date);

  // Validate date
  if (isNaN(past.getTime())) return "Invalid date";

  const diffMs = now.getTime() - past.getTime();
  const diffMinutes = Math.floor(diffMs / 60000);

  if (diffMinutes < 1) return "Just now";
  if (diffMinutes < 60) return `${diffMinutes} minute${diffMinutes > 1 ? "s" : ""} ago`;

  const diffHours = Math.floor(diffMinutes / 60);
  if (diffHours < 24) return `${diffHours} hour${diffHours > 1 ? "s" : ""} ago`;

  const diffDays = Math.floor(diffHours / 24);
  return `${diffDays} day${diffDays > 1 ? "s" : ""} ago`;
}

export function removeTags(str?: string | null): string {
  if (!str) return "";
  return str.replace(/<[^>]*>/g, "");
}
