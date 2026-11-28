"use client";

import { Coins, TrendingUp } from "lucide-react";

export function AssetPortfolioSection() {
  const assets = [
    {
      assetClass: "Equities / Index",
      holdings: "VOO, VT, MSFT",
      totalCost: "Rp 1,204,000,000",
      currentValue: "Rp 1,498,200,000",
      netReturn: "+Rp 294,200,000 (+24.4%)",
      isPositive: true,
    },
    {
      assetClass: "Treasury & Bonds",
      holdings: "US 10Y Note, BND",
      totalCost: "Rp 500,000,000",
      currentValue: "Rp 518,000,000",
      netReturn: "+Rp 18,000,000 (+3.6%)",
      isPositive: true,
    },
    {
      assetClass: "Gold & Commodities",
      holdings: "Allocated Bullion",
      totalCost: "Rp 250,000,000",
      currentValue: "Rp 296,000,000",
      netReturn: "+Rp 46,000,000 (+18.4%)",
      isPositive: true,
    },
    {
      assetClass: "Digital Assets",
      holdings: "Cold Storage (BTC)",
      totalCost: "Rp 380,000,000",
      currentValue: "Rp 423,000,000",
      netReturn: "+Rp 43,000,000 (+11.3%)",
      isPositive: true,
    },
    {
      assetClass: "Liquid Cash / FX",
      holdings: "USD, EUR, JPY",
      totalCost: "Rp 330,000,000",
      currentValue: "Rp 330,100,000",
      netReturn: "+Rp 100,000 (0.0%)",
      isPositive: true,
    },
  ];

  return (
    <div className="bg-card rounded-xl p-6 sm:p-8 border border-border shadow-sm scroll-mt-20 sm:scroll-mt-24" id="assets">
      <div className="flex flex-col md:flex-row md:items-end justify-between gap-6 pb-6 border-b border-border/60">
        <div>
          <div className="flex items-center gap-2 font-mono text-xs uppercase tracking-widest text-muted-foreground">
            <Coins className="size-3.5" />
            Consolidated Wealth Reports
          </div>
          <h2 className="text-2xl sm:text-4xl font-bold text-foreground tracking-tight mt-2">
            Every asset class unified in one complete report.
          </h2>
          <p className="text-sm sm:text-base text-muted-foreground mt-2 max-w-2xl leading-relaxed">
            Consolidate equities, bonds, crypto, and cash into one balance sheet. Track cost basis against real-time market value with clear return calculations.
          </p>
        </div>

        <div className="text-left md:text-right bg-muted/30 p-3.5 rounded-lg border border-border/40 shrink-0">
          <div className="font-mono text-xs text-muted-foreground">
            Total Unrealized Gains
          </div>
          <div className="text-2xl sm:text-3xl font-extrabold text-success font-mono mt-0.5 flex items-center md:justify-end gap-1.5">
            <TrendingUp className="size-5" />
            +Rp 381,400,000
          </div>
        </div>
      </div>

      {/* Asset Table */}
      <div className="overflow-x-auto mt-6">
        <table className="w-full text-left text-sm">
          <thead>
            <tr className="text-muted-foreground font-mono text-xs border-b border-border/60">
              <th className="py-3 px-2 font-semibold">Asset Class</th>
              <th className="py-3 px-2 font-semibold">Holdings</th>
              <th className="py-3 px-2 font-semibold">Total Cost</th>
              <th className="py-3 px-2 font-semibold">Current Value</th>
              <th className="py-3 px-2 font-semibold text-right">Net Return</th>
            </tr>
          </thead>
          <tbody className="font-mono text-xs divide-y divide-border/30">
            {assets.map((item) => (
              <tr
                key={item.assetClass}
                className="hover:bg-muted/40 transition-colors duration-150"
              >
                <td className="py-3 px-2 text-foreground font-semibold font-sans">
                  {item.assetClass}
                </td>
                <td className="py-3 px-2 text-muted-foreground font-mono">
                  {item.holdings}
                </td>
                <td className="py-3 px-2 text-muted-foreground">
                  {item.totalCost}
                </td>
                <td className="py-3 px-2 text-foreground font-medium">
                  {item.currentValue}
                </td>
                <td className="py-3 px-2 text-success text-right font-semibold">
                  {item.netReturn}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
