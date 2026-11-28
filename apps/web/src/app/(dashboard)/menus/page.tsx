import MenuList from "./_components/menu-list";
import type { Metadata } from "next";
import { MenusProvider } from "./_components/menu-provider";

export const metadata: Metadata = {
  title: "Menu",
};

export default function MenuPage() {
  return (
    <MenusProvider>
      <MenuList />
    </MenusProvider>
  );
}
