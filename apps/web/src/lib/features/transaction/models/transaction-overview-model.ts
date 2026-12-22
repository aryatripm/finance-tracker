import { TransactionResponse } from "./transaction-model";

export type TransactionOverviewResponse = {
  totalTodayTransactions: number;
  totalTodayIncome: string;
  totalTodayExpense: string;
  yesterdayTransactions?: number;
  yesterdayIncome?: string;
  yesterdayExpense?: string;
  categories: Array<{
    id: number;
    name: string;
    budget?: string | number | null;
    usedBudget?: string | number | null;
    remainingBudget?: string | number | null;
  }>;
  lastSevenDaysTransactionCount: Array<{
    description: string;
    expense: number;
    income: number;
  }>;
  lastFourWeeksTransactionCount: Array<{
    description: string;
    expense: number;
    income: number;
  }>;
  lastTwelveMonthsTransactionCount: Array<{
    description: string;
    expense: number;
    income: number;
  }>;
  todayBigTransactions: Array<TransactionResponse>;
  todayBigTransactionCategories: Array<{
    description: string;
    expense: number;
    income: number;
  }>;
  recentTransactions: Array<TransactionResponse>;
};
