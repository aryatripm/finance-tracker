import * as React from "react";
import * as LucideIcons from "lucide-react";
import { Button } from "@/components/ui/button";
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/components/ui/popover";
import { Input } from "@/components/ui/input";
import { Search } from "lucide-react";

export interface IconPickerProps {
  value?: string;
  onChange: (value: string) => void;
}

export function IconPicker({ value, onChange }: IconPickerProps) {
  const [search, setSearch] = React.useState("");
  const [isOpen, setIsOpen] = React.useState(false);

  // get valid icon names
  const iconList = React.useMemo(() => {
    return Object.keys(LucideIcons).filter(
      (key) => key !== "createLucideIcon" && key !== "default" && typeof (LucideIcons as any)[key] === "function" || typeof (LucideIcons as any)[key] === "object"
    ).filter(key => /^[A-Z]/.test(key)); // Only components start with uppercase
  }, []);

  const filteredIcons = React.useMemo(() => {
    if (!search) return iconList.slice(0, 50);
    return iconList
      .filter((iconName) =>
        iconName.toLowerCase().includes(search.toLowerCase())
      )
      .slice(0, 50);
  }, [search, iconList]);

  const CurrentIcon = (value && (LucideIcons as any)[value]);

  return (
    <Popover open={isOpen} onOpenChange={setIsOpen}>
      <PopoverTrigger asChild>
        <Button
          variant="outline"
          role="combobox"
          className="w-full justify-start text-left font-normal px-3"
        >
          {value ? (
            <div className="flex items-center gap-2">
              {CurrentIcon && <CurrentIcon className="h-4 w-4" />}
              <span className="truncate">{value}</span>
            </div>
          ) : (
            <span className="text-muted-foreground">Select an icon</span>
          )}
        </Button>
      </PopoverTrigger>
      <PopoverContent className="w-[300px] p-0" align="start">
        <div className="flex items-center border-b px-3">
          <Search className="mr-2 h-4 w-4 shrink-0 opacity-50" />
          <Input
            placeholder="Search icons..."
            className="flex h-11 w-full rounded-md bg-transparent py-3 text-sm outline-none placeholder:text-muted-foreground disabled:cursor-not-allowed disabled:opacity-50 border-0 focus-visible:ring-0 px-0 shadow-none"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>
        <div className="h-[250px] overflow-y-auto p-2">
          <div className="grid grid-cols-5 gap-2">
            {filteredIcons.map((iconName) => {
              const IconComponent = (LucideIcons as any)[iconName];
              return (
                <Button
                  key={iconName}
                  variant="ghost"
                  type="button"
                  className={`flex h-10 w-10 p-0 items-center justify-center ${
                    value === iconName ? "bg-accent text-accent-foreground" : ""
                  }`}
                  onClick={() => {
                    onChange(iconName);
                    setIsOpen(false);
                  }}
                  title={iconName}
                >
                  <IconComponent className="h-4 w-4" />
                </Button>
              );
            })}
          </div>
          {filteredIcons.length === 0 && (
            <div className="py-6 text-center text-sm text-muted-foreground">
              No icon found.
            </div>
          )}
        </div>
      </PopoverContent>
    </Popover>
  );
}
