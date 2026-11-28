export interface MenuResponse {
  id: number;
  name: string;
  path: string | null;
  icon: string | null;
  order: number;
  module: {
    id: number;
    name: string;
    moduleGroupId: number | null;
  } | null; // null jika menu umum (seperti Profile/Settings dasar)
  children: MenuResponse[];
  parent?: {
    id: number;
    name: string;
    path?: string | null;
    icon?: string | null;
    order?: number;
  } | null;
}

export interface SidebarResponse {
  id: number; // ID ModuleGroup, atau 0 untuk fallback "Others"
  name: string; // Nama ModuleGroup (cth: "Financial", "Note Taker", "Others")
  icon: string | null; // Icon ModuleGroup
  dashboardUrl: string | null;
  menus: MenuResponse[]; // Daftar top-level menus milik modul dalam grup ini
}

export interface CreateMenuRequest {
  name: string; // Wajib (NotBlank)
  path?: string;
  icon?: string;
  order?: number;
  parentId?: number | null;
  moduleId?: number | null; // Opsional, isi ID modul terkait (atau null jika menu umum)
}

export interface UpdateMenuRequest {
  name?: string;
  path?: string;
  icon?: string;
  order?: number;
  parentId?: number | null;
  moduleId?: number | null;
}

export type MenuRequest = CreateMenuRequest | UpdateMenuRequest;
