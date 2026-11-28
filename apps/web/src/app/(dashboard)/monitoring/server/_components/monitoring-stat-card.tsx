"use client";

import { cn } from "@/lib/utils";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { getSeverityBgColor, getSeverityColor } from "@/lib/helpers/monitoring-helper";
import type { LucideIcon } from "lucide-react";

interface MonitoringStatCardProps {
  title: string;
  icon: LucideIcon;
  value: string;
  percent?: number;
  subtitle?: string;
  showProgress?: boolean;
}

export default function MonitoringStatCard({
  title,
  icon: Icon,
  value,
  percent,
  subtitle,
  showProgress = false,
}: MonitoringStatCardProps) {
  return (
    <Card className="relative overflow-hidden">
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="text-sm font-medium">{title}</CardTitle>
        <Icon className="h-4 w-4 text-muted-foreground" />
      </CardHeader>
      <CardContent>
        <div
          className={cn(
            "text-3xl font-bold tabular-nums",
            percent !== undefined && getSeverityColor(percent),
          )}
        >
          {value}
        </div>
        {subtitle && (
          <p className="mt-1 text-xs text-muted-foreground">{subtitle}</p>
        )}
        {showProgress && percent !== undefined && (
          <div className="mt-3">
            <div className="h-2 w-full overflow-hidden rounded-full bg-muted">
              <div
                className={cn(
                  "h-full rounded-full transition-all duration-500 ease-out",
                  getSeverityBgColor(percent),
                )}
                style={{ width: `${Math.min(percent, 100)}%` }}
              />
            </div>
          </div>
        )}
      </CardContent>

      {/* Subtle glow effect based on severity */}
      {percent !== undefined && percent >= 80 && (
        <div className="pointer-events-none absolute inset-0 rounded-xl bg-destructive/5" />
      )}
    </Card>
  );
}
