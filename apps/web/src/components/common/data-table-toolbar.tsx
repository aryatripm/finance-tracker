import { Table } from "@tanstack/react-table";
import { Input } from "../ui/input";
import { Button } from "../ui/button";
import { CalendarIcon, CheckIcon, EyeIcon, PlusCircleIcon, XIcon } from "lucide-react";
import {
  DropdownMenu,
  DropdownMenuCheckboxItem,
  DropdownMenuContent,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "../ui/dropdown-menu";
import { Separator } from "../ui/separator";
import { Popover, PopoverContent, PopoverTrigger } from "../ui/popover";
import { Badge } from "../ui/badge";
import { cn } from "@/lib/utils";
import {
  Command,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
  CommandSeparator,
} from "../ui/command";
import useDebounce from "@/hooks/use-debounce";
import { useEffect, useState } from "react";
import { Calendar } from "../ui/calendar";
import { DateRange } from "react-day-picker";

type DataTableToolbarProps<TData> = {
  table: Table<TData>;
  searchPlaceholder?: string;
  searchKey?: string;
  filters?: {
    columnId: string;
    title: string;
    options: {
      label: string;
      value: string;
      icon?: React.ComponentType<{ className?: string }>;
    }[];
  }[];
  dateFilter?: {
    columnId: string;
    type: "date" | "datetime";
    range: "single" | "range";
  };
};

export function DataTableToolbar<TData>({
  table,
  searchPlaceholder = "Filter...",
  searchKey,
  filters = [],
  dateFilter,
}: DataTableToolbarProps<TData>) {
  const isFiltered = table.getState().columnFilters.length > 0 || table.getState().globalFilter;
  const debounce = useDebounce();
  const [searchValue, setSearchValue] = useState<string>(() =>
    searchKey
      ? ((table.getColumn(searchKey)?.getFilterValue() as string) ?? "")
      : (table.getState().globalFilter ?? ""),
  );

  const currentGlobal = table.getState().globalFilter as string | undefined;
  const currentColumnFilter = searchKey
    ? (table.getState().columnFilters.find((f) => f.id === searchKey)?.value as string | undefined)
    : undefined;

  useEffect(() => {
    if (searchKey) {
      setSearchValue(currentColumnFilter ?? "");
    } else {
      setSearchValue(currentGlobal ?? "");
    }
  }, [currentGlobal, currentColumnFilter, searchKey]);

  const [openDate, setOpenDate] = useState(false);
  const [date, setDate] = useState<DateRange | undefined>(undefined);
  const columnDate = dateFilter ? table.getColumn(dateFilter.columnId) : null;

  const formatDate = (d: Date) => {
    if (!d) return "";
    const yyyy = d.getFullYear();
    const mm = String(d.getMonth() + 1).padStart(2, "0");
    const dd = String(d.getDate()).padStart(2, "0");
    return `${yyyy}-${mm}-${dd}`;
  };

  return (
    <div className="flex items-center justify-between">
      <div className="flex flex-1 flex-col-reverse items-start gap-y-2 sm:flex-row sm:items-center sm:space-x-2">
        {searchKey ? (
          <Input
            placeholder={searchPlaceholder}
            value={searchValue}
            onChange={(event) => {
              const val = event.target.value;
              setSearchValue(val);
              debounce(() => table.getColumn(searchKey)?.setFilterValue(val), 500);
            }}
            className="h-8 w-[150px] lg:w-[250px]"
          />
        ) : (
          <Input
            placeholder={searchPlaceholder}
            value={searchValue}
            onChange={(event) => {
              const val = event.target.value;
              setSearchValue(val);
              debounce(() => table.setGlobalFilter(val), 500);
            }}
            className="h-8 w-[150px] lg:w-[250px]"
          />
        )}
        <div className="flex gap-x-2">
          {filters.map((filter) => {
            const column = table.getColumn(filter.columnId);
            const facets = column?.getFacetedUniqueValues();
            const selectedValues = new Set(column?.getFilterValue() as string[]);
            if (!column) return null;
            return (
              <Popover key={filter.columnId}>
                <PopoverTrigger asChild>
                  <Button variant="outline" size="sm" className="h-8 border-dashed">
                    <PlusCircleIcon className="size-4" />
                    {filter.title}
                    {selectedValues?.size > 0 && (
                      <>
                        <Separator orientation="vertical" className="mx-2 h-4" />
                        <Badge
                          variant="secondary"
                          className="rounded-sm px-1 font-normal lg:hidden"
                        >
                          {selectedValues.size}
                        </Badge>
                        <div className="hidden space-x-1 lg:flex">
                          {selectedValues.size > 2 ? (
                            <Badge variant="secondary" className="rounded-sm px-1 font-normal">
                              {selectedValues.size} selected
                            </Badge>
                          ) : (
                            filter.options
                              .filter((option) => selectedValues.has(option.value))
                              .map((option) => (
                                <Badge
                                  variant="secondary"
                                  key={option.value}
                                  className="rounded-sm px-1 font-normal"
                                >
                                  {option.label}
                                </Badge>
                              ))
                          )}
                        </div>
                      </>
                    )}
                  </Button>
                </PopoverTrigger>
                <PopoverContent className="w-[200px] p-0" align="start">
                  <Command>
                    <CommandInput placeholder={filter.title} />
                    <CommandList>
                      <CommandEmpty>No results found.</CommandEmpty>
                      <CommandGroup>
                        {filter.options.map((option) => {
                          const isSelected = selectedValues.has(option.value);
                          return (
                            <CommandItem
                              key={option.value}
                              onSelect={() => {
                                if (isSelected) {
                                  selectedValues.delete(option.value);
                                } else {
                                  selectedValues.add(option.value);
                                }
                                const filterValues = Array.from(selectedValues);
                                column?.setFilterValue(
                                  filterValues.length ? filterValues : undefined,
                                );
                              }}
                            >
                              <div
                                className={cn(
                                  "border-primary flex size-4 items-center justify-center rounded-sm border",
                                  isSelected
                                    ? "bg-primary text-primary-foreground"
                                    : "opacity-50 [&_svg]:invisible",
                                )}
                              >
                                <CheckIcon className={cn("text-background h-4 w-4")} />
                              </div>
                              {option.icon && (
                                <option.icon className="text-muted-foreground size-4" />
                              )}
                              <span>{option.label}</span>
                              {facets?.get(option.value) && (
                                <span className="ms-auto flex h-4 w-4 items-center justify-center font-mono text-xs">
                                  {facets.get(option.value)}
                                </span>
                              )}
                            </CommandItem>
                          );
                        })}
                      </CommandGroup>
                      {selectedValues.size > 0 && (
                        <>
                          <CommandSeparator />
                          <CommandGroup>
                            <CommandItem
                              onSelect={() => column?.setFilterValue(undefined)}
                              className="justify-center text-center"
                            >
                              Clear filters
                            </CommandItem>
                          </CommandGroup>
                        </>
                      )}
                    </CommandList>
                  </Command>
                </PopoverContent>
              </Popover>
            );
          })}
        </div>
        {dateFilter && (
          <div className="flex">
            <Popover open={openDate} onOpenChange={setOpenDate}>
              <PopoverTrigger asChild>
                <Button variant="outline" id="date" className="w-48 justify-between font-normal">
                  {date === undefined
                    ? "Select date"
                    : dateFilter.range === "single"
                      ? date?.from.toLocaleDateString()
                      : dateFilter.range === "range"
                        ? date.from?.toLocaleDateString() + " - " + date.to?.toLocaleDateString()
                        : "Select date"}
                  <CalendarIcon />
                </Button>
              </PopoverTrigger>
              <PopoverContent className="w-auto p-0" align="start">
                {dateFilter.range === "single" ? (
                  <Calendar
                    mode="single"
                    animate
                    selected={date?.from}
                    captionLayout="dropdown"
                    onSelect={(d) => {
                      setDate({ from: d as Date, to: d as Date });
                      if (!columnDate) return;
                      const sel = d as Date | undefined;
                      if (sel) {
                        columnDate.setFilterValue([`eq ${formatDate(sel)}`]);
                      } else {
                        columnDate.setFilterValue(undefined);
                      }
                    }}
                  />
                ) : dateFilter.range === "range" ? (
                  <Calendar
                    mode="range"
                    animate
                    selected={date}
                    captionLayout="dropdown"
                    onSelect={(d) => {
                      setDate(d);
                      if (!columnDate) return;
                      const from = (d as DateRange | undefined)?.from;
                      const to = (d as DateRange | undefined)?.to;
                      if (from && to) {
                        const fromStr = formatDate(from);
                        const toStr = formatDate(to);
                        columnDate.setFilterValue([
                          `ge ${fromStr} and ${dateFilter.columnId} le ${toStr}`,
                        ]);
                      } else if (!from && !to) {
                        columnDate.setFilterValue(undefined);
                        setDate(undefined);
                      }
                    }}
                  />
                ) : null}
              </PopoverContent>
            </Popover>
          </div>
        )}
        {isFiltered && (
          <Button
            variant="ghost"
            onClick={() => {
              table.resetColumnFilters();
              table.setGlobalFilter("");
              setDate(undefined);
            }}
            className="h-8 px-2 lg:px-3"
          >
            Reset
            <XIcon className="ms-2 h-4 w-4" />
          </Button>
        )}
      </div>
      <DropdownMenu modal={false}>
        <DropdownMenuTrigger asChild>
          <Button variant="outline" size="sm" className="ms-auto hidden h-8 lg:flex">
            <EyeIcon className="size-4" />
            View
          </Button>
        </DropdownMenuTrigger>
        <DropdownMenuContent align="end" className="w-[150px]">
          <DropdownMenuLabel>Toggle columns</DropdownMenuLabel>
          <DropdownMenuSeparator />
          {table
            .getAllColumns()
            .filter((column) => typeof column.accessorFn !== "undefined" && column.getCanHide())
            .map((column) => {
              return (
                <DropdownMenuCheckboxItem
                  key={column.id}
                  className="capitalize"
                  checked={column.getIsVisible()}
                  onCheckedChange={(value) => column.toggleVisibility(!!value)}
                >
                  {column.id}
                </DropdownMenuCheckboxItem>
              );
            })}
        </DropdownMenuContent>
      </DropdownMenu>
    </div>
  );
}
