import { TransactionCategoryResponse } from "./transaction-category-model";
import { TransactionResponse } from "./transaction-model";

export type RecurringTransactionItem = {
  id: number;
  name: string;
  amount: string | number;
  type: string;
  period: string;
  frequency: number;
  startDate?: string;
  category?: {
    id: number;
    name: string;
    icon?: string | null;
  } | null;
};

export type DailyCashFlowItem = {
  date: string;
  income: number;
  expense: number;
  net: number;
};

export type TransactionChartItem = {
  date?: string;
  label?: string;
  description?: string;
  expense: number;
  income: number;
  net?: number;
};

export type TransactionReportResponse = {
  daysOfWeek: Array<string>;
  daysOfMonth: string;
  month: number;
  year: number;
  totalIncome: string;
  totalExpense: string;
  total: string;
  categories: Array<TransactionCategoryResponse>;
  biggestTransaction?: Array<TransactionResponse>;
  biggestTransactions?: Array<TransactionResponse>;
  recurringTransactions?: Array<RecurringTransactionItem>;
  dailyCashFlow?: Array<DailyCashFlowItem>;
  comparison?: {
    incomeGrowthPercentage: number;
    expenseGrowthPercentage: number;
    netGrowthPercentage: number;
    previousMonthIncome: string;
    previousMonthExpense: string;
    previousMonthTotal: string;
  };
  summaryCounts?: {
    totalTransactions: number;
    incomeTransactions: number;
    expenseTransactions: number;
  };
  averages?: {
    dailyAverageExpense: string;
    dailyAverageIncome: string;
  };
};
