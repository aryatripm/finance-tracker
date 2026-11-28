import transactionReportRepository from "@/lib/features/transaction/repositories/transaction-report-repository";
import { parseFiltersState } from "@/lib/helpers/query-helper";

export async function report(month: number, year: number) {
  try {
    const res = await transactionReportRepository().report(month, year);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Transaction Report Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getTransactionChart(
  month: number,
  year: number,
  categories: number[] = [],
  groupBy: "daily" | "weekly" | "monthly" = "daily",
  monthsBack: number = 3,
  range?: string,
) {
  try {
    // Call with modern structured params
    const res = await transactionReportRepository().transactions({
      month,
      year,
      groupBy,
      monthsBack,
      categoryIds: categories,
    });

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Transaction Chart Report Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}
export async function getCategoriesChart(
  month: number,
  year: number,
  categories: number[],
  range: string,
) {
  try {
    if (!range) {
      return { data: [], status: "success" };
    }
    const parts = range.split("-");
    const firstDay = parts[0] || "1";
    const lastDay = parts[1] || firstDay;
    const firstDate = `${year.toString()}-${month.toString().padStart(2, "0")}-${firstDay.padStart(2, "0")}`;
    const lastDate = `${year.toString()}-${month.toString().padStart(2, "0")}-${lastDay.padStart(2, "0")}`;
    const filterCategories = categories.map((c) => "category.id eq " + c).join(" or ");
    let filter = "";
    if (categories.length > 0) {
      filter = `${filterCategories} and date ge ${firstDate} and date le ${lastDate}`;
    } else {
      filter = `date ge ${firstDate} and date le ${lastDate}`;
    }

    const res = await transactionReportRepository().categories(filter);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Transaction Categories Report Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}
