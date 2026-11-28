import { Metadata } from "next";
import Link from "next/link";

export const metadata: Metadata = {
  title: "Privacy Policy | Finance Tracker",
  description: "Privacy Policy for Finance Tracker - An open-source personal finance management application",
};

export default function PrivacyPolicyPage() {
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
              Privacy Policy
            </h1>
            <p className="mt-2 text-base text-neutral-600 dark:text-neutral-400">
              Last updated: November 2026
            </p>
          </div>

          {/* Content Sections */}
          <div className="space-y-12">
            <section>
              <h2 className="text-2xl font-bold text-neutral-950 dark:text-neutral-50 mb-4">
                1. Introduction &amp; Nature of the Application
              </h2>
              <p className="text-neutral-700 dark:text-neutral-300 leading-relaxed">
                Finance Tracker (&quot;we&quot;, &quot;us&quot;, &quot;our&quot;, or &quot;the Application&quot;)
                is an open-source personal finance management application. It is designed to help users
                self-host and manage their personal financial records with full data ownership.
              </p>
              <p className="mt-4 text-neutral-700 dark:text-neutral-300 leading-relaxed">
                We respect your personal privacy. This Privacy Policy details what information is collected,
                how it is processed on self-hosted infrastructure, and your rights regarding your data.
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-bold text-neutral-950 dark:text-neutral-50 mb-4">
                2. Information We Collect
              </h2>
              <div className="space-y-4">
                <div>
                  <h3 className="text-lg font-semibold text-neutral-900 dark:text-neutral-100 mb-2">
                    A. Account Information
                  </h3>
                  <p className="text-neutral-700 dark:text-neutral-300">
                    When you register, we collect basic credentials including your username, email
                    address, and a securely hashed password.
                  </p>
                </div>
                <div>
                  <h3 className="text-lg font-semibold text-neutral-900 dark:text-neutral-100 mb-2">
                    B. Financial, Transaction &amp; Asset Data
                  </h3>
                  <p className="text-neutral-700 dark:text-neutral-300 mb-2">
                    Finance Tracker offers transaction recording, budgeting, and asset tracking tools.
                    Data is collected exclusively through user-initiated methods:
                  </p>
                  <ul className="list-disc list-inside space-y-1 text-neutral-700 dark:text-neutral-300 pl-2">
                    <li>
                      <strong>Email Forwarding:</strong> When you forward transaction receipts to your
                      configured forwarding alias, the server parses the email body to extract
                      transaction dates, amounts, merchants, and categories.
                    </li>
                    <li>
                      <strong>Bank Statement Bulk Upload:</strong> Statements (such as PDF files)
                      uploaded manually by you to import transaction histories.
                    </li>
                    <li>
                      <strong>Manual Creation:</strong> Transaction details, recurring expense rules,
                      financial assets, budgets, and custom categories created within the dashboard or iOS app.
                    </li>
                  </ul>
                </div>
                <div>
                  <h3 className="text-lg font-semibold text-neutral-900 dark:text-neutral-100 mb-2">
                    C. Roles &amp; Application Preferences
                  </h3>
                  <p className="text-neutral-700 dark:text-neutral-300">
                    We store role assignments, menu permissions, API keys, and UI customization settings
                    to deliver authorized dashboard access.
                  </p>
                </div>
              </div>
            </section>

            <section>
              <h2 className="text-2xl font-bold text-neutral-950 dark:text-neutral-50 mb-4">
                3. How We Use Your Information
              </h2>
              <ul className="space-y-3 text-neutral-700 dark:text-neutral-300">
                <li className="flex gap-3">
                  <span className="text-blue-500 mt-1">•</span>
                  <span>To authenticate users, manage secure sessions, and control role-based access.</span>
                </li>
                <li className="flex gap-3">
                  <span className="text-blue-500 mt-1">•</span>
                  <span>
                    To parse incoming transaction emails, bulk bank statements, and display budgeting
                    insights, asset summaries, and financial reports on your dashboard.
                  </span>
                </li>
                <li className="flex gap-3">
                  <span className="text-blue-500 mt-1">•</span>
                  <span>
                    To maintain server performance, conduct audit logging, and safeguard system security.
                  </span>
                </li>
              </ul>
            </section>

            <section>
              <h2 className="text-2xl font-bold text-neutral-950 dark:text-neutral-50 mb-4">
                4. Infrastructure &amp; Third-Party Services
              </h2>
              <div className="rounded-lg border border-neutral-200 dark:border-neutral-800 p-4 space-y-3 text-neutral-700 dark:text-neutral-300">
                <div>
                  <h3 className="text-base font-semibold text-neutral-900 dark:text-neutral-100">
                    Self-Hosted Ingestion &amp; Storage
                  </h3>
                  <p className="mt-1 text-sm text-neutral-600 dark:text-neutral-400">
                    Email forwarding, transaction parsing, database operations, and file storage run on
                    your self-hosted server environment.
                  </p>
                </div>
                <div>
                  <h3 className="text-base font-semibold text-neutral-900 dark:text-neutral-100">
                    No Google OAuth / Gmail API Access
                  </h3>
                  <p className="mt-1 text-sm text-neutral-600 dark:text-neutral-400">
                    The Application does not request or hold bank passwords or Google OAuth mailbox tokens.
                    Transaction ingestion relies solely on emails you explicitly forward or files you upload.
                  </p>
                </div>
                <div>
                  <h3 className="text-base font-semibold text-neutral-900 dark:text-neutral-100">
                    No Third-Party Ad Networks or Data Brokers
                  </h3>
                  <p className="mt-1 text-sm text-neutral-600 dark:text-neutral-400">
                    We never sell, rent, monetize, or disclose your personal or financial data to
                    third-party advertising networks or data brokers.
                  </p>
                </div>
              </div>
            </section>

            <section>
              <h2 className="text-2xl font-bold text-neutral-950 dark:text-neutral-50 mb-4">
                5. Data Retention &amp; Soft Delete Policy
              </h2>
              <p className="text-neutral-700 dark:text-neutral-300 leading-relaxed mb-4">
                Finance Tracker employs a <strong>soft delete</strong> architecture. When you delete a
                transaction, category, asset, or uploaded file, the item is flagged as deleted and
                immediately excluded from active dashboard views, calculations, and summaries.
              </p>
            </section>

            <section>
              <h2 className="text-2xl font-bold text-neutral-950 dark:text-neutral-50 mb-4">
                6. Cookies &amp; Local Storage
              </h2>
              <div className="space-y-3 text-neutral-700 dark:text-neutral-300">
                <div className="rounded-lg border border-neutral-200 dark:border-neutral-800 p-3">
                  <p className="font-semibold text-neutral-900 dark:text-neutral-100">
                    Authentication Cookies (accessToken &amp; refreshToken)
                  </p>
                  <p className="text-sm text-neutral-600 dark:text-neutral-400 mt-1">
                    First-party, HTTP-only cookies used exclusively to verify your identity and
                    maintain active login sessions.
                  </p>
                </div>
                <div className="rounded-lg border border-neutral-200 dark:border-neutral-800 p-3">
                  <p className="font-semibold text-neutral-900 dark:text-neutral-100">
                    Local Storage (Theme Preference)
                  </p>
                  <p className="text-sm text-neutral-600 dark:text-neutral-400 mt-1">
                    Client-side local storage is used solely to store your display mode preference (Light or Dark theme).
                  </p>
                </div>
              </div>
            </section>

            <section>
              <h2 className="text-2xl font-bold text-neutral-950 dark:text-neutral-50 mb-4">
                7. Contact Information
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
