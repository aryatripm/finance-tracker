"use client";

import { Lock, Shield, EyeOff } from "lucide-react";

export function SecuritySection() {
  const cards = [
    {
      icon: Lock,
      title: "Zero Bank Credentials",
      description:
        "No passwords, account numbers, or MFA tokens required. All logging operates strictly through forwarded email receipts and secure webhooks.",
    },
    {
      icon: Shield,
      title: "Isolated & Private Storage",
      description:
        "Your financial logs and reports are protected by strict row-level security and isolated database sandboxing.",
    },
    {
      icon: EyeOff,
      title: "No Ads or Data Brokers",
      description:
        "Zero ad tracking or data brokers. Your financial history remains confidential and accessible only to you.",
    },
  ];

  return (
    <section className="w-full px-4 sm:px-6 lg:px-8 py-20 bg-muted/30 border-y border-border/40 scroll-mt-16 sm:scroll-mt-20" id="security">
      <div className="max-w-7xl mx-auto">
        <div className="max-w-2xl mb-12">
          <div className="font-mono text-xs uppercase tracking-widest text-muted-foreground mb-2">
            Privacy First Architecture
          </div>
          <h2 className="text-2xl sm:text-4xl font-bold text-foreground tracking-tight">
            Security guarantees you can trust.
          </h2>
          <p className="text-base text-muted-foreground mt-3">
            Designed to protect your financial sovereignty. Zero credentials held, zero data sold.
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {cards.map((c) => {
            const Icon = c.icon;
            return (
              <div
                key={c.title}
                className="p-6 bg-card border border-border rounded-xl shadow-xs hover:border-border/80 transition-all flex flex-col justify-between"
              >
                <div>
                  <div className="w-10 h-10 rounded-lg bg-muted flex items-center justify-center text-foreground mb-4">
                    <Icon className="size-5" />
                  </div>
                  <h3 className="text-lg font-bold text-foreground">
                    {c.title}
                  </h3>
                  <p className="text-sm text-muted-foreground mt-2.5 leading-relaxed">
                    {c.description}
                  </p>
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </section>
  );
}
