"use client";

import { Separator } from "@/components/ui/separator";
import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { cn } from "@/lib/utils";
import { useState } from "react";
import AccountGeneral from "./account-general";
import AccountAPIKeys from "./account-api-keys";
import AccountPreferences from "./account-preferences";
import { ApiKeysProvider } from "./api-keys-provider";

const tabs = [
  { name: "General", value: "general" },
  { name: "API Keys", value: "api-keys" },
  { name: "Preferences", value: "preferences" },
];

type ViewMode = "general" | "api-keys" | "preferences";

export default function Account() {
  const [tab, setTab] = useState<ViewMode>("general");

  return (
    <div
      className={cn(
        'max-sm:has-[div[role="toolbar"]]:mb-16', // Add margin bottom to the table on mobile when the toolbar is visible
        "flex flex-1 flex-col gap-4",
      )}
    >
      <div className="flex flex-1 flex-col gap-4 sm:gap-6">
        <Tabs
          defaultValue="general"
          className="gap-4"
          onValueChange={(value) => setTab(value as ViewMode)}
        >
          <TabsList className="h-fit! w-full rounded-none border-b bg-transparent p-0 sm:justify-start">
            {tabs.map((tab) => (
              <TabsTrigger
                key={tab.value}
                value={tab.value}
                className="data-[state=active]:border-primary dark:data-[state=active]:border-primary rounded-none border-0 border-b-2 border-transparent data-[state=active]:shadow-none! sm:flex-0 dark:data-[state=active]:bg-transparent"
              >
                {tab.name}
              </TabsTrigger>
            ))}
          </TabsList>
        </Tabs>
        <div className="mt-4">
          {tab === "general" && <AccountGeneral />}
          {tab === "api-keys" && (
            <ApiKeysProvider>
              <AccountAPIKeys />
            </ApiKeysProvider>
          )}
          {tab === "preferences" && <AccountPreferences />}
        </div>
      </div>
    </div>
  );
}
