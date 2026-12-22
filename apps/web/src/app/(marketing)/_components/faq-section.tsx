"use client";

import { useState } from "react";
import { ChevronDown, HelpCircle } from "lucide-react";

export function FaqSection() {
  const [openIndex, setOpenIndex] = useState<number | null>(0);

  const faqs = [
    {
      q: "How does automatic bank integration work without login passwords?",
      a: "Forward BCA transaction alert emails or upload BCA PDF statements, or configure Apple Shortcuts / custom webhooks for any bank or e-wallet. The parser extracts amounts, merchants, and dates automatically—no bank passwords required.",
    },
    {
      q: "What financial reports are included?",
      a: "You get interactive daily cash flow heatmaps, net inflow versus outflow totals, monthly savings rate tracking, budget utilization meters, and unified multi-asset portfolio reports.",
    },
    {
      q: "Can Financial Tracker move money or initiate transfers?",
      a: "Never. The architecture is strictly read-only and non-custodial. It cannot execute ACH transfers, card debits, or account modifications.",
    },
    {
      q: "How does mobile shortcut logging work?",
      a: "Using Apple Shortcuts or webhook triggers, payment notifications (like Apple Pay or SMS debit alerts) send a background webhook that logs the expense in less than a second.",
    },
    {
      q: "Is my financial data secure and private?",
      a: "Yes. All records reside in isolated, sandboxed databases with strict row-level security. We never sell data to brokers or advertisers.",
    },
  ];

  return (
    <section className="w-full px-4 sm:px-6 lg:px-8 py-20 max-w-4xl mx-auto scroll-mt-16 sm:scroll-mt-20" id="faq">
      <div className="text-center mb-12">
        <div className="inline-flex items-center gap-1.5 font-mono text-xs uppercase tracking-widest text-muted-foreground mb-2">
          <HelpCircle className="size-3.5" />
          Frequently Asked Questions
        </div>
        <h2 className="text-2xl sm:text-4xl font-bold text-foreground tracking-tight">
          Common Questions &amp; Answers
        </h2>
        <p className="text-base text-muted-foreground mt-3">
          Quick details on automated logging, privacy guarantees, and financial reporting.
        </p>
      </div>

      <div className="space-y-3">
        {faqs.map((faq, idx) => {
          const isOpen = openIndex === idx;
          return (
            <div
              key={faq.q}
              className="bg-card border border-border rounded-xl overflow-hidden transition-colors"
            >
              <button
                onClick={() => setOpenIndex(isOpen ? null : idx)}
                className="w-full p-5 text-left flex items-center justify-between gap-4 font-semibold text-foreground text-sm sm:text-base hover:bg-muted/40 transition-colors"
                aria-expanded={isOpen}
              >
                <span>{faq.q}</span>
                <ChevronDown
                  className={`size-4 text-muted-foreground shrink-0 transition-transform duration-200 ${
                    isOpen ? "rotate-180 text-foreground" : ""
                  }`}
                />
              </button>
              {isOpen && (
                <div className="px-5 pb-5 pt-1 text-sm text-muted-foreground leading-relaxed border-t border-border/40">
                  {faq.a}
                </div>
              )}
            </div>
          );
        })}
      </div>
    </section>
  );
}
