import { ModuleResponse } from "@/lib/features/module/models/module-model";
import { MenuResponse } from "../../menu/models/menu-model";

export type ModuleGroupRequest = {
  name: string;
  icon: string;
  dashboardUrl: string;
};

export type ModuleGroupResponse = {
  id: number;
  name: string;
  icon: string;
  dashboardUrl: string;
  menus?: Array<MenuResponse>;
  modules?: Array<ModuleResponse>;
};
