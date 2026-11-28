import type { Metadata } from "next";
import { AssetsProvider } from "./_components/asset-provider";
import AssetsList from "./_components/asset-list";

export const metadata: Metadata = {
    title: "Assets",
};

export default function AssetPage() {
    return (
        <AssetsProvider>
            <AssetsList />
        </AssetsProvider>
    );
}
