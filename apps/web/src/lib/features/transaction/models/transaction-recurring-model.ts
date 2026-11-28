import { TransactionCategoryResponse } from "./transaction-category-model";

export type Period = "DAILY" | "WEEKLY" | "MONTHLY" | "YEARLY";

export type TransactionRecurringRequest = {
  name: string;
  period: Period;
  frequency: number;
  startDate: string;
};

export type TransactionRecurringResponse = {
  id: number;
  name: string;
  period: Period;
  frequency: number;
  startDate: string;
};

export type TransactionOccurrence = {
  id: number;
  transactionId: number;
  date: string;
  description: string;
  amount: number;
  type: string;
  category: TransactionCategoryResponse;
  isExists: boolean;
  status: "UPCOMING" | "EXISTED";
};
