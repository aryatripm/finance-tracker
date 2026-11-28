export type AssetType =
  | "STOCK"
  | "FOREX"
  | "CRYPTO"
  | "PROPERTY"
  | "VEHICLE"
  | "GOLD"
  | "CASH"
  | "BOND"
  | "MUTUAL_FUND"
  | "OTHER";

export type AssetResponse = {
  id: number;
  name: string;
  type: AssetType;
  symbol?: string;
  quantity: number;
  purchasePrice: number;
  currentPrice: number;
  currency?: string;
  purchaseDate?: string;
  notes?: string;

  // Computed fields from backend
  totalCost: number;
  totalValue: number;
  profitLoss: number;
  profitLossPercentage: number;

  createdBy?: string;
  createdDate?: string;
  lastModifiedBy?: string;
  lastModifiedDate?: string;
};

export type AssetTypeBreakdown = {
  type: AssetType;
  count: number;
  totalCost: number;
  totalValue: number;
  profitLoss: number;
};

export type AssetSummaryResponse = {
  totalCost: number;
  totalValue: number;
  totalProfitLoss: number;
  totalProfitLossPercentage: number;
  breakdown: AssetTypeBreakdown[];
};

export type CreateAssetRequest = {
  name: string;
  type?: AssetType;
  symbol?: string;
  quantity?: number;
  purchasePrice?: number;
  currentPrice?: number;
  currency?: string;
  purchaseDate?: string;
  notes?: string;
};

export type UpdateAssetRequest = {
  name?: string;
  type?: AssetType;
  symbol?: string;
  quantity?: number;
  purchasePrice?: number;
  currentPrice?: number;
  currency?: string;
  purchaseDate?: string;
  notes?: string;
};
