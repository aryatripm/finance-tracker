"use client";

import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { toast } from "sonner";
import { cn } from "@/lib/utils";
import {
  loadCurrentMonitoring,
  loadRecentHistory,
} from "../_actions/monitoring-action";
import type { MonitoringResponse } from "@/lib/features/monitoring/models/monitoring-model";
import {
  formatBytes,
  formatTime,
} from "@/lib/helpers/monitoring-helper";
import { Button } from "@/components/ui/button";
import {
  Select,
  SelectContent,
  SelectGroup,
  SelectItem,
  SelectLabel,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Skeleton } from "@/components/ui/skeleton";
import {
  Cpu,
  MemoryStick,
  HardDrive,
  Network,
  Activity,
  RefreshCw,
} from "lucide-react";
import MonitoringStatCard from "./monitoring-stat-card";
import MonitoringChart from "./monitoring-chart";

const TIME_RANGES = [
  { value: "15", label: "Last 15 min" },
  { value: "30", label: "Last 30 min" },
  { value: "60", label: "Last 1 hour" },
  { value: "360", label: "Last 6 hours" },
  { value: "1440", label: "Last 24 hours" },
] as const;

function getBucketMinutes(minutes: number): number | undefined {
  if (minutes <= 30) return undefined; // raw data
  if (minutes <= 60) return 2;
  if (minutes <= 360) return 5;
  return 15; // 24h
}

export default function ServerMonitoring() {
  const [timeRange, setTimeRange] = useState<string>("60");
  const minutes = parseInt(timeRange, 10);
  const bucketMinutes = getBucketMinutes(minutes);

  // Live snapshot — auto-refresh every 10 seconds
  const {
    data: currentData,
    isLoading: isCurrentLoading,
    refetch: refetchCurrent,
  } = useQuery({
    queryKey: ["monitoring-current"],
    queryFn: async () => {
      const res = await loadCurrentMonitoring();
      if (res.status === "error") {
        toast.error("Failed to load monitoring data", {
          description: res.message,
        });
      }
      return res;
    },
    refetchInterval: 10000,
  });

  // History data — refreshes when time range changes
  const {
    data: historyData,
    isLoading: isHistoryLoading,
    refetch: refetchHistory,
  } = useQuery({
    queryKey: ["monitoring-history", minutes, bucketMinutes],
    queryFn: async () => {
      const res = await loadRecentHistory(minutes, bucketMinutes);
      if (res.status === "error") {
        toast.error("Failed to load history data", {
          description: res.message,
        });
      }
      return res;
    },
    refetchInterval: 30000,
  });

  const current = currentData?.data as MonitoringResponse | undefined;
  const history = (historyData?.data || []) as MonitoringResponse[];

  const handleRefresh = () => {
    refetchCurrent();
    refetchHistory();
  };

  // Prepare chart data
  const chartData = history.map((item) => ({
    time: item.recordedAt,
    cpuLoad: Number(item.cpuLoadPercent?.toFixed(1) ?? 0),
    systemLoad: Number(item.systemLoadAverage?.toFixed(2) ?? 0),
    memoryLoad: Number(item.memoryLoadPercent?.toFixed(1) ?? 0),
    diskLoad: Number(item.diskLoadPercent?.toFixed(1) ?? 0),
    networkRx: item.networkRxBytes ?? 0,
    networkTx: item.networkTxBytes ?? 0,
  }));

  return (
    <div
      className={cn(
        'max-sm:has-[div[role="toolbar"]]:mb-16',
        "flex flex-1 flex-col gap-4",
      )}
    >
      <div className="flex flex-1 flex-col gap-4 sm:gap-6">
        {/* Header */}
        <div className="flex flex-wrap items-end justify-between gap-2">
          <div>
            <h2 className="text-2xl font-bold tracking-tight">
              Server Monitoring
            </h2>
            <p className="text-muted-foreground">
              Real-time server resource usage and historical trends
            </p>
          </div>
          <div className="flex items-center gap-2">
            <Select value={timeRange} onValueChange={setTimeRange}>
              <SelectTrigger className="w-full max-w-44">
                <SelectValue placeholder="Select range" />
              </SelectTrigger>
              <SelectContent>
                <SelectGroup>
                  <SelectLabel>Time Range</SelectLabel>
                  {TIME_RANGES.map((range) => (
                    <SelectItem key={range.value} value={range.value}>
                      {range.label}
                    </SelectItem>
                  ))}
                </SelectGroup>
              </SelectContent>
            </Select>
            <Button
              variant="outline"
              size="icon"
              onClick={handleRefresh}
              title="Refresh"
            >
              <RefreshCw className="h-4 w-4" />
            </Button>
          </div>
        </div>

        {/* Live Status Indicator */}
        <div className="flex items-center gap-2 text-sm text-muted-foreground">
          <span className="relative flex h-2.5 w-2.5">
            <span className="absolute inline-flex h-full w-full animate-ping rounded-full bg-success opacity-75" />
            <span className="relative inline-flex h-2.5 w-2.5 rounded-full bg-success" />
          </span>
          <span>
            Live — Auto-refresh every 10s
            {current?.recordedAt && (
              <> · Last update: {formatTime(current.recordedAt)}</>
            )}
          </span>
        </div>

        {/* Stat Cards */}
        {isCurrentLoading ? (
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {Array.from({ length: 4 }).map((_, i) => (
              <Skeleton key={i} className="h-[140px] rounded-xl" />
            ))}
          </div>
        ) : (
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            <MonitoringStatCard
              title="CPU Load"
              icon={Cpu}
              value={`${current?.cpuLoadPercent?.toFixed(1) ?? "0.0"}%`}
              percent={current?.cpuLoadPercent ?? 0}
              subtitle={`System Load Avg: ${current?.systemLoadAverage?.toFixed(2) ?? "0.00"}`}
              showProgress
            />
            <MonitoringStatCard
              title="Memory Usage"
              icon={MemoryStick}
              value={`${current?.memoryLoadPercent?.toFixed(1) ?? "0.0"}%`}
              percent={current?.memoryLoadPercent ?? 0}
              subtitle={`${formatBytes(current?.memoryUsedBytes ?? 0)} / ${formatBytes(current?.memoryTotalBytes ?? 0)}`}
              showProgress
            />
            <MonitoringStatCard
              title="Disk Usage"
              icon={HardDrive}
              value={`${current?.diskLoadPercent?.toFixed(1) ?? "0.0"}%`}
              percent={current?.diskLoadPercent ?? 0}
              subtitle={`${formatBytes(current?.diskUsedBytes ?? 0)} / ${formatBytes(current?.diskTotalBytes ?? 0)}`}
              showProgress
            />
            <MonitoringStatCard
              title="Network I/O"
              icon={Network}
              value={`↓ ${formatBytes(current?.networkRxBytes ?? 0)}`}
              subtitle={`↑ ${formatBytes(current?.networkTxBytes ?? 0)}`}
            />
          </div>
        )}

        {/* Charts */}
        {isHistoryLoading ? (
          <div className="grid gap-4 lg:grid-cols-2">
            {Array.from({ length: 3 }).map((_, i) => (
              <Skeleton
                key={i}
                className={cn(
                  "h-[300px] rounded-xl",
                  i === 2 && "lg:col-span-2",
                )}
              />
            ))}
          </div>
        ) : (
          <div className="grid gap-4 lg:grid-cols-2">
            <MonitoringChart
              title="CPU & System Load"
              description="CPU utilization and system load average"
              icon={Cpu}
              data={chartData}
              dataKeys={[
                { key: "cpuLoad", color: "#3b82f6", label: "CPU %" },
                {
                  key: "systemLoad",
                  color: "#8b5cf6",
                  label: "System Load",
                },
              ]}
              xAxisFormatter={(value) => formatTime(value)}
              yAxisFormatter={(value) => `${value}%`}
              tooltipFormatter={(value) => `${value}`}
              unit="%"
            />
            <MonitoringChart
              title="Memory & Disk"
              description="Memory and disk usage percentage"
              icon={Activity}
              data={chartData}
              dataKeys={[
                {
                  key: "memoryLoad",
                  color: "#10b981",
                  label: "Memory %",
                },
                {
                  key: "diskLoad",
                  color: "#f59e0b",
                  label: "Disk %",
                },
              ]}
              xAxisFormatter={(value) => formatTime(value)}
              yAxisFormatter={(value) => `${value}%`}
              tooltipFormatter={(value) => `${value}%`}
              unit="%"
            />
            <MonitoringChart
              title="Network Traffic"
              description="Received (Rx) vs Transmitted (Tx) bytes"
              icon={Network}
              data={chartData}
              dataKeys={[
                {
                  key: "networkRx",
                  color: "#06b6d4",
                  label: "Rx (Received)",
                },
                {
                  key: "networkTx",
                  color: "#f43f5e",
                  label: "Tx (Transmitted)",
                },
              ]}
              xAxisFormatter={(value) => formatTime(value)}
              yAxisFormatter={(value) => formatBytes(value)}
              tooltipFormatter={(value) => formatBytes(value)}
            />
          </div>
        )}
      </div>
    </div>
  );
}
