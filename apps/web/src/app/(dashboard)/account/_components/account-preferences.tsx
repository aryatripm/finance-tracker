"use client";

import { useSyncExternalStore } from "react";
import { useTheme } from "next-themes";
import { Monitor, Moon, Sun } from "lucide-react";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Separator } from "@/components/ui/separator";

const THEME_OPTIONS = [
  { value: "light", label: "Light", icon: Sun },
  { value: "dark", label: "Dark", icon: Moon },
  { value: "system", label: "System", icon: Monitor },
] as const;

const emptySubscribe = () => () => {};

export default function AccountPreferences() {
  const { theme, setTheme } = useTheme();
  const mounted = useSyncExternalStore(
    emptySubscribe,
    () => true,
    () => false,
  );

  const browserLocale =
    mounted && typeof navigator !== "undefined" ? navigator.language : "en-US";
  const browserTimezone =
    mounted && typeof Intl !== "undefined"
      ? Intl.DateTimeFormat().resolvedOptions().timeZone
      : "UTC";

  return (
    <section className="py-3">
      <div className="mx-auto max-w-7xl">
        <div className="grid grid-cols-1 gap-10 lg:grid-cols-3">
          <div className="flex flex-col space-y-1">
            <h3 className="font-semibold">Appearance</h3>
            <p className="text-muted-foreground text-sm">
              Choose how Finance Tracker looks across your workspace.
            </p>
          </div>
          <div className="space-y-4 lg:col-span-2">
            <Card>
              <CardHeader>
                <CardTitle className="text-base">Color Theme</CardTitle>
                <CardDescription>
                  Select a light or dark theme, or sync automatically with your
                  operating system.
                </CardDescription>
              </CardHeader>
              <CardContent className="flex flex-wrap gap-3">
                {THEME_OPTIONS.map((option) => {
                  const Icon = option.icon;
                  const isActive = mounted && theme === option.value;
                  return (
                    <Button
                      key={option.value}
                      type="button"
                      variant={isActive ? "default" : "outline"}
                      onClick={() => setTheme(option.value)}
                      className="min-w-28 justify-start gap-2"
                    >
                      <Icon className="size-4" />
                      {option.label}
                    </Button>
                  );
                })}
              </CardContent>
            </Card>
          </div>
        </div>
        <Separator className="my-10" />
        <div className="grid grid-cols-1 gap-10 lg:grid-cols-3">
          <div className="flex flex-col space-y-1">
            <h3 className="font-semibold">Display &amp; Regional</h3>
            <p className="text-muted-foreground text-sm">
              Timestamps and number formatting adapt to your browser locale.
            </p>
          </div>
          <div className="space-y-4 lg:col-span-2">
            <Card>
              <CardContent className="grid gap-4 pt-6 sm:grid-cols-2">
                <div>
                  <p className="text-xs font-medium text-muted-foreground">
                    Detected Locale
                  </p>
                  <p className="mt-1 font-mono text-sm">{browserLocale}</p>
                </div>
                <div>
                  <p className="text-xs font-medium text-muted-foreground">
                    Time Zone
                  </p>
                  <p className="mt-1 font-mono text-sm">{browserTimezone}</p>
                </div>
              </CardContent>
            </Card>
          </div>
        </div>
      </div>
    </section>
  );
}
