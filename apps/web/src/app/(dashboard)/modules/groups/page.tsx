import ModuleGroupsList from "./_components/module-group-list";
import type { Metadata } from "next";
import { ModuleGroupsProvider } from "./_components/module-group-provider";

export const metadata: Metadata = {
  title: "Module Groups",
};

export default function ModuleGroupPage() {
  return (
    <ModuleGroupsProvider>
      <ModuleGroupsList />
    </ModuleGroupsProvider>
  );
}
