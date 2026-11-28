package com.financetracker.features.transaction.parser;

import com.financetracker.features.transaction.parser.model.ParsedTransaction;

import java.util.List;

public interface BankStatementParser {

    /**
     * Checks if this parser supports parsing the given statement text.
     *
     * @param text Extracted text from statement
     * @return true if supported, false otherwise
     */
    boolean supports(String text);

    /**
     * Parses transactions from the statement text.
     *
     * @param text Extracted text from statement
     * @return List of parsed raw transactions
     */
    List<ParsedTransaction> parse(String text);
}
