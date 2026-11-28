export type MonitoringResponse = {
  recordedAt: string;
  cpuLoadPercent: number;
  memoryTotalBytes: number;
  memoryUsedBytes: number;
  memoryLoadPercent: number;
  diskTotalBytes: number;
  diskUsedBytes: number;
  diskLoadPercent: number;
  networkRxBytes: number;
  networkTxBytes: number;
  systemLoadAverage: number;
};
