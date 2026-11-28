export type TransactionCategoryResponse = {
  id: number;
  name: string;
  icon?: string | null;
  parent?: {
    id: number;
    name: string;
    budget?: string | number | null;
    usedBudget?: string | number | null;
    remainingBudget?: string | number | null;
    allocationPercentage?: number | null;
  } | null;
  children?: Array<{
    id: number;
    name: string;
    icon?: string | null;
    budget?: string | number | null;
    usedBudget?: string | number | null;
    remainingBudget?: string | number | null;
    allocationPercentage?: number | null;
  }>;
  user?: {
    id: string;
    username: string;
    email: string;
    role?: {
      id: string;
      name: string;
    };
  };
  budget?: string | number | null;
  usedBudget?: string | number | null;
  remainingBudget?: string | number | null;
  allocationPercentage?: number | null;
};

export type TransactionCategoryRequest = {
  name: string;
  icon?: string | null;
  parentId?: number | null;
  budget?: number | string;
};
