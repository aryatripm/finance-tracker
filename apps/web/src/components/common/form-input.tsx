import { FieldValues, Path, UseFormReturn } from "react-hook-form";
import {
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "../ui/form";
import { Input } from "../ui/input";
import { Textarea } from "../ui/textarea";
import {
  InputGroup,
  InputGroupAddon,
  InputGroupInput,
  InputGroupText,
} from "../ui/input-group";
import {
  Select,
  SelectContent,
  SelectGroup,
  SelectItem,
  SelectLabel,
  SelectTrigger,
  SelectValue,
} from "../ui/select";
import { CalendarIcon, Check, X, XCircleIcon } from "lucide-react";
import { Checkbox } from "../ui/checkbox";
import { Label } from "../ui/label";
import { Button } from "../ui/button";
import { CommandItem } from "../ui/command";
import { Popover, PopoverContent, PopoverTrigger } from "../ui/popover";
import { Calendar } from "../ui/calendar";
import React from "react";
import { IconPicker } from "./icon-picker";
type FormInputType =
  | "text"
  | "textarea"
  | "textgroup"
  | "number"
  | "select"
  | "checkbox"
  | "file"
  | "date"
  | "password"
  | "icon-picker";

type FormInputProps<T extends FieldValues> = {
  form: UseFormReturn<T>;
  name: Path<T>;
  label: string;
  placeholder?: string;
  type?: FormInputType;
  textGroupProps?: GroupTextProps;
  selectOptions?: { value: string | number; label: string }[];
  checkboxOptions?: { value: string | number; label: string }[];
  fileOptions?: { multiple?: boolean };
};

type GroupTextProps = {
  prefix?: string | React.ReactNode;
  suffix?: string | React.ReactNode;
};

export default function FormInput<T extends FieldValues>({
  form,
  name,
  label,
  placeholder,
  type = "text",
  textGroupProps,
  selectOptions,
  checkboxOptions,
  fileOptions,
}: FormInputProps<T>) {
  return (
    <FormField
      control={form.control}
      name={name}
      render={({ field: { ...rest } }) => (
        <FormItem>
          <FormLabel>{label}</FormLabel>
          <FormControl>
            {type === "textarea" ? (
              <Textarea
                {...rest}
                placeholder={placeholder}
                autoComplete="off"
                className="resize-none"
              />
            ) : type === "textgroup" ? (
              <InputGroup>
                <InputGroupAddon>
                  {typeof textGroupProps?.prefix === "string" ? (
                    <InputGroupText>{textGroupProps?.prefix}</InputGroupText>
                  ) : (
                    textGroupProps?.prefix
                  )}
                </InputGroupAddon>
                <InputGroupInput
                  {...rest}
                  placeholder={placeholder}
                  className="!pl-1"
                />
                <InputGroupAddon align="inline-end">
                  {typeof textGroupProps?.suffix === "string" ? (
                    <InputGroupText>{textGroupProps?.suffix}</InputGroupText>
                  ) : (
                    textGroupProps?.suffix
                  )}
                </InputGroupAddon>
              </InputGroup>
            ) : type === "select" ? (
              <div className="relative">
                <Select
                  {...rest}
                  value={String(rest.value) || ""}
                  onValueChange={rest.onChange}
                >
                  <SelectTrigger className="w-full">
                    <SelectValue placeholder={placeholder} />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectGroup>
                      <SelectLabel>{label}</SelectLabel>
                      {selectOptions?.map((option) => (
                        <SelectItem
                          key={option.value}
                          value={option.value.toString()}
                        >
                          {option.label}
                        </SelectItem>
                      ))}
                    </SelectGroup>
                  </SelectContent>
                </Select>
                {rest.value && (
                  <button
                    type="button"
                    onClick={() => rest.onChange("")}
                    className="absolute right-10 top-1/2 -translate-y-1/2 text-muted-foreground hover:text-foreground"
                  >
                    <X className="w-4 h-4" />
                  </button>
                )}
              </div>
            ) : type === "date" ? (
              <div className="relative">
                <Popover>
                  <PopoverTrigger asChild>
                    <Button
                      variant="outline"
                      data-empty={!rest.value}
                      className="data-[empty=true]:text-muted-foreground w-full justify-start text-left font-normal"
                    >
                      <CalendarIcon />
                      {rest.value ? (
                        (() => {
                          const d =
                            (rest.value as any) instanceof Date
                              ? rest.value
                              : new Date(rest.value as any);
                          return d.toLocaleDateString("en-CA");
                        })()
                      ) : (
                        <span>Pick a date</span>
                      )}
                    </Button>
                  </PopoverTrigger>
                  <PopoverContent className="w-auto p-0">
                    <Calendar
                      mode="single"
                      selected={
                        rest.value
                          ? (rest.value as any) instanceof Date
                            ? rest.value.toLocaleDateString("en-CA")
                            : rest.value
                          : undefined
                      }
                      onSelect={(d) =>
                        rest.onChange(d.toLocaleDateString("en-CA"))
                      }
                    />
                  </PopoverContent>
                </Popover>
                {rest.value && (
                  <button
                    type="button"
                    onClick={() => rest.onChange("")}
                    className="absolute right-10 top-1/2 -translate-y-1/2 text-muted-foreground hover:text-foreground"
                  >
                    <X className="w-4 h-4" />
                  </button>
                )}
              </div>
            ) : type === "checkbox" ? (
              <div>
                {checkboxOptions?.map((option) => (
                  <div
                    key={option.value}
                    className="flex items-center gap-3 mb-2"
                  >
                    <Checkbox
                      id={`${name}-${option.value}`}
                      value={option.value}
                      checked={
                        Array.isArray(rest.value)
                          ? rest.value.includes(option.value)
                          : false
                      }
                      onCheckedChange={(checked) => {
                        if (Array.isArray(rest.value)) {
                          if (checked) {
                            rest.onChange([...rest.value, option.value]);
                          } else {
                            rest.onChange(
                              rest.value.filter((val) => val !== option.value),
                            );
                          }
                        }
                      }}
                    />
                    <Label htmlFor={`${name}-${option.value}`}>
                      {option.label}
                    </Label>
                  </div>
                ))}
              </div>
            ) : type === "number" ? (
              <Input
                {...rest}
                type="number"
                placeholder={placeholder}
                autoComplete="off"
                value={rest.value ?? 0}
                onChange={(e) => {
                  const v = e.target.value;
                  rest.onChange(v === "" ? undefined : Number(v));
                }}
              />
            ) : type === "file" ? (
              <div>
                <Input
                  // {...rest}
                  name={rest.name}
                  ref={rest.ref}
                  type="file"
                  placeholder={placeholder}
                  // value={""}
                  onChange={(e) => {
                    const files = e.target.files;
                    if (fileOptions?.multiple && files) {
                      rest.onChange(Array.from(files));
                    } else if (files) {
                      rest.onChange(files[0]);
                    }
                  }}
                  {...fileOptions}
                />
              </div>
            ) : type === "icon-picker" ? (
              <IconPicker
                value={String(rest.value || "")}
                onChange={rest.onChange}
              />
            ) : (
              <Input
                {...rest}
                type={type}
                placeholder={placeholder}
                autoComplete="off"
              />
            )}
          </FormControl>
          <FormMessage className="text-xs" />
        </FormItem>
      )}
    />
  );
}
