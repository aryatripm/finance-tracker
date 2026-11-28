import ModulesList from "./_components/module-list";
import type { Metadata } from "next";
import { ModulesProvider } from "./_components/module-provider";

export const metadata: Metadata = {
  title: "Modules",
};

export default function ModulePage() {
  return (
    <ModulesProvider>
      <ModulesList />
    </ModulesProvider>
  );
}
