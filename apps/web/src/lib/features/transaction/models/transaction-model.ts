export type TransactionResponse = {
  id: number;
  description: string;
  amount: string;
  type: string;
  date: string;
  category: {
    id: number;
    name: string;
    icon?: string | null;
  };
  recurring: {
    id: number;
    name: string;
    period: string;
    frequency: number;
    startDate: string;
  } | null;
  user: {
    id: string;
    username: string;
    email: string;
  };
};

export type TransactionRequest = {
  description: string;
  amount: string;
  type: string;
  date: string;
  categoryId?: number;
  recurringId?: number;
};

export type TransactionBulkRequest = {
  transactions: TransactionRequest[];
};

export type UpdateCategoryBulkRequest = {
  transactionIds: number[];
  categoryId: number;
};
