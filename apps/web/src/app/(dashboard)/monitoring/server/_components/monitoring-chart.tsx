"use client";

import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import {
  ChartConfig,
  ChartContainer,
  ChartTooltip,
  ChartTooltipContent,
} from "@/components/ui/chart";
import {
  Area,
  AreaChart,
  CartesianGrid,
  XAxis,
  YAxis,
} from "recharts";
import type { LucideIcon } from "lucide-react";

interface MonitoringChartProps {
  title: string;
  description?: string;
  icon?: LucideIcon;
  data: Record<string, unknown>[];
  dataKeys: {
    key: string;
    color: string;
    label: string;
  }[];
  xAxisKey?: string;
  xAxisFormatter?: (value: string) => string;
  yAxisFormatter?: (value: number) => string;
  tooltipFormatter?: (value: number) => string;
  unit?: string;
}

export default function MonitoringChart({
  title,
  description,
  icon: Icon,
  data,
  dataKeys,
  xAxisKey = "time",
  xAxisFormatter,
  yAxisFormatter,
  tooltipFormatter,
  unit,
}: MonitoringChartProps) {
  const chartConfig: ChartConfig = dataKeys.reduce(
    (acc, { key, color, label }) => {
      acc[key] = { label, color };
      return acc;
    },
    {} as ChartConfig,
  );

  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <div>
          <CardTitle className="text-sm font-medium">{title}</CardTitle>
          {description && (
            <CardDescription className="mt-1">{description}</CardDescription>
          )}
        </div>
        {Icon && <Icon className="h-4 w-4 text-muted-foreground" />}
      </CardHeader>
      <CardContent>
        <ChartContainer
          config={chartConfig}
          className="h-[200px] w-full"
        >
          <AreaChart
            accessibilityLayer
            data={data}
            margin={{ left: 0, right: 12, top: 4, bottom: 0 }}
          >
            <CartesianGrid vertical={false} strokeDasharray="3 3" />
            <XAxis
              dataKey={xAxisKey}
              tickLine={false}
              axisLine={false}
              tickMargin={8}
              tickFormatter={xAxisFormatter}
              fontSize={11}
            />
            <YAxis
              tickLine={false}
              axisLine={false}
              tickMargin={4}
              tickFormatter={
                yAxisFormatter ||
                ((value: number) => (unit ? `${value}${unit}` : `${value}`))
              }
              fontSize={11}
              width={45}
            />
            <ChartTooltip
              cursor={false}
              content={
                <ChartTooltipContent
                  formatter={
                    tooltipFormatter
                      ? (value, name) => {
                          const config = chartConfig[name as string];
                          return (
                            <div className="flex items-center justify-between gap-8">
                              <span className="text-muted-foreground">
                                {config?.label || name}
                              </span>
                              <span className="font-mono font-medium tabular-nums">
                                {tooltipFormatter(value as number)}
                              </span>
                            </div>
                          );
                        }
                      : undefined
                  }
                />
              }
            />
            <defs>
              {dataKeys.map(({ key, color }) => (
                <linearGradient
                  key={`fill-${key}`}
                  id={`fill-${key}`}
                  x1="0"
                  y1="0"
                  x2="0"
                  y2="1"
                >
                  <stop
                    offset="5%"
                    stopColor={color}
                    stopOpacity={0.8}
                  />
                  <stop
                    offset="95%"
                    stopColor={color}
                    stopOpacity={0.05}
                  />
                </linearGradient>
              ))}
            </defs>
            {dataKeys.map(({ key, color }) => (
              <Area
                key={key}
                dataKey={key}
                type="monotone"
                fill={`url(#fill-${key})`}
                fillOpacity={0.4}
                stroke={color}
                strokeWidth={2}
              />
            ))}
          </AreaChart>
        </ChartContainer>
      </CardContent>
    </Card>
  );
}
