import { Metadata } from "next";
import Link from "next/link";

export const metadata: Metadata = {
  title: "Terms & Conditions | Finance Tracker",
  description: "Terms & Conditions for Finance Tracker - An open-source personal finance management application",
};

export default function TermsConditionPage() {
  return (
    <div className="flex flex-col min-h-screen bg-background">
      {/* Header */}
      <header className="flex h-16 shrink-0 items-center justify-between border-b border-neutral-200 px-4 sm:px-8 dark:border-neutral-800">
        <Link href="/" className="text-lg font-bold tracking-tight hover:opacity-80 transition-opacity">
          Finance Tracker
        </Link>
        <Link
          href="/dashboard"
          className="text-sm font-medium text-neutral-600 hover:text-neutral-950 dark:text-neutral-400 dark:hover:text-neutral-50 transition-colors"
        >
          Dashboard &rarr;
        </Link>
      </header>

      {/* Main Content */}
      <main className="flex-1">
        <div className="mx-auto max-w-4xl px-4 py-12 sm:px-6 lg:px-8">
          {/* Title Section */}
          <div className="mb-12">
            <h1 className="text-4xl font-bold tracking-tight text-neutral-950 dark:text-neutral-50">
              Terms &amp; Conditions
            </h1>
            <p className="mt-2 text-base text-neutral-600 dark:text-neutral-400">
              Last updated: November 2026
            </p>
          </div>

          {/* Content Sections */}
          <div className="space-y-12">
            <section>
              <h2 className="text-2xl font-bold text-neutral-950 dark:text-neutral-50 mb-4">
                1. Acceptance of Terms
              </h2>
              <p className="text-neutral-700 dark:text-neutral-300 leading-relaxed">
                By creating an account, accessing, or using Finance Tracker (&quot;the Application&quot;),
                you agree to be bound by these Terms &amp; Conditions and the applicable open-source MIT License.
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-bold text-neutral-950 dark:text-neutral-50 mb-4">
                2. Nature of the Service
              </h2>
              <p className="text-neutral-700 dark:text-neutral-300 leading-relaxed">
                Finance Tracker is provided as an open-source personal finance management platform
                strictly on an &quot;AS IS&quot; and &quot;AS AVAILABLE&quot; basis without warranties
                or service-level agreements (SLAs).
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-bold text-neutral-950 dark:text-neutral-50 mb-4">
                3. Financial &amp; Advisory Disclaimer
              </h2>
              <div className="rounded-lg border border-blue-200 bg-blue-50/50 dark:border-blue-900/50 dark:bg-blue-950/20 p-5 space-y-3">
                <h3 className="text-base font-semibold text-blue-950 dark:text-blue-100">
                  Not a Financial or Professional Advisory Service
                </h3>
                <p className="text-sm text-blue-900/90 dark:text-blue-200/90 leading-relaxed">
                  Finance Tracker is solely a personal bookkeeping, expense tracking, and asset
                  monitoring tool. <strong>It is not a bank, certified financial planner (CFP),
                  investment advisor, licensed accountant, or payment service provider.</strong>
                </p>
                <p className="text-sm text-blue-900/90 dark:text-blue-200/90 leading-relaxed">
                  <strong>Verification of Parsed Data:</strong> Automated extraction from forwarded emails
                  or bank statement uploads may occasionally misinterpret merchant names, categories, or
                  amounts. You are solely responsible for verifying the accuracy of all recorded transactions.
                </p>
              </div>
            </section>

            <section>
              <h2 className="text-2xl font-bold text-neutral-950 dark:text-neutral-50 mb-4">
                4. User Accounts &amp; Security
              </h2>
              <p className="text-neutral-700 dark:text-neutral-300 leading-relaxed">
                You are solely responsible for maintaining the confidentiality of your login credentials
                and API keys used to access the Application.
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-bold text-neutral-950 dark:text-neutral-50 mb-4">
                5. Data Deletion &amp; Soft Delete Mechanism
              </h2>
              <p className="text-neutral-700 dark:text-neutral-300 leading-relaxed">
                When you delete records within the Application (including transactions, categories, assets,
                or uploaded files), they are processed through a <strong>soft delete</strong> mechanism so
                they are immediately hidden from your active user interfaces and calculations.
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-bold text-neutral-950 dark:text-neutral-50 mb-4">
                6. Contact Information
              </h2>
              <div className="rounded-lg bg-neutral-50 dark:bg-neutral-900 border border-neutral-200 dark:border-neutral-800 p-4">
                <p className="text-neutral-700 dark:text-neutral-300">
                  <span className="font-semibold">Maintainer:</span> Arya Majiah
                </p>
                <p className="mt-2 text-neutral-700 dark:text-neutral-300">
                  <span className="font-semibold">Email:</span>{" "}
                  <a
                    href="mailto:09ofarya@gmail.com"
                    className="text-blue-600 dark:text-blue-400 hover:underline"
                  >
                    09ofarya@gmail.com
                  </a>
                </p>
                <p className="mt-2 text-neutral-700 dark:text-neutral-300">
                  <span className="font-semibold">Application:</span> Finance Tracker (Open-Source Project)
                </p>
              </div>
            </section>
          </div>
        </div>
      </main>
    </div>
  );
}
