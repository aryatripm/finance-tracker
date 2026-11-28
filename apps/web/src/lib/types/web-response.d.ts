export type WebResponse<T> = {
  data?: T;
  paging?: {
    currentPage: number;
    totalPage: number;
    size: number;
    totalItem: number;
  };
  errors?: string;
};
