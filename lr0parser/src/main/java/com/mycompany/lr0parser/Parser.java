package com.mycompany.lr0parser;

import java.util.*;

public class Parser {

    public static class Rule {
        public int      number;
        public String   lhs;
        public String[] rhs;

        public Rule(int number, String lhs, String[] rhs) {
            this.number = number;
            this.lhs    = lhs;
            this.rhs    = rhs;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder(lhs).append(" -> ");
            for (String s : rhs) sb.append(s).append(" ");
            return sb.toString().trim();
        }
    }

    public static class Item {
        public Rule rule;
        public int  dot;

        public Item(Rule rule, int dot) {
            this.rule = rule;
            this.dot  = dot;
        }

        public boolean isComplete()      { return dot == rule.rhs.length; }
        public String  symbolAfterDot()  { return isComplete() ? null : rule.rhs[dot]; }
        public Item    advance()         { return new Item(rule, dot + 1); }

        public String toString() {
            StringBuilder sb = new StringBuilder(rule.lhs).append(" -> ");
            for (int i = 0; i < rule.rhs.length; i++) {
                if (i == dot) sb.append(". ");
                sb.append(rule.rhs[i]).append(" ");
            }
            if (dot == rule.rhs.length) sb.append(".");
            return sb.toString().trim();
        }

        public boolean equals(Object o) {
            if (!(o instanceof Item)) return false;
            Item other = (Item) o;
            return this.rule.number == other.rule.number && this.dot == other.dot;
        }

        public int hashCode() { return rule.number * 1000 + dot; }
    }

    public static class State {
        public int                 id;
        public Set<Item>           items;
        public Map<String,Integer> transitions;

        public State(int id, Set<Item> items) {
            this.id          = id;
            this.items       = items;
            this.transitions = new LinkedHashMap<>();
        }
    }

    public List<Rule>             rules;
    public Set<String>            nonTerminals;
    public List<String>           terminals;
    public List<State>            states;
    public List<Map<String,String>> actionTable;
    public List<Map<String,String>> gotoTable;
    public List<String>           messages;

    public Parser() {
        rules        = new ArrayList<>();
        nonTerminals = new LinkedHashSet<>();
        terminals    = new ArrayList<>();
        states       = new ArrayList<>();
        actionTable  = new ArrayList<>();
        gotoTable    = new ArrayList<>();
        messages     = new ArrayList<>();
    }

    public void loadGrammar(String text) throws Exception {
        rules.clear(); nonTerminals.clear(); terminals.clear(); messages.clear();

        String[] lines = text.split("\n");
        List<String[]> rawRules = new ArrayList<>();

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            if (!line.contains("->")) throw new Exception("Line missing '->':  " + line);

            String[] parts = line.split("->", 2);
            String   lhs   = parts[0].trim();
            String   rhs   = parts[1].trim();

            if (lhs.isEmpty()) throw new Exception("Left side is empty in:  " + line);
            if (rhs.isEmpty()) throw new Exception("Right side is empty in:  " + line);

            nonTerminals.add(lhs);
            rawRules.add(new String[]{lhs, rhs});
        }

        if (rawRules.isEmpty()) throw new Exception("No rules found.");

        String startSymbol = rawRules.get(0)[0];
        String augName     = startSymbol + "'";
        while (nonTerminals.contains(augName)) augName += "'";

        nonTerminals.add(augName);
        rules.add(new Rule(0, augName, new String[]{startSymbol}));

        for (int i = 0; i < rawRules.size(); i++) {
            String[] rhs = rawRules.get(i)[1].split("\\s+");
            rules.add(new Rule(i + 1, rawRules.get(i)[0], rhs));
        }

        Set<String> allRhs = new LinkedHashSet<>();
        for (Rule r : rules)
            for (String sym : r.rhs) allRhs.add(sym);

        for (String sym : allRhs)
            if (!nonTerminals.contains(sym)) terminals.add(sym);

        if (!terminals.contains("$")) terminals.add("$");
    }

    public Set<Item> closure(Set<Item> startItems) {
        Set<Item> result  = new LinkedHashSet<>(startItems);
        boolean   changed = true;
        while (changed) {
            changed = false;
            List<Item> toAdd = new ArrayList<>();
            for (Item item : result) {
                String sym = item.symbolAfterDot();
                if (sym != null && nonTerminals.contains(sym)) {
                    for (Rule rule : rules) {
                        if (rule.lhs.equals(sym)) {
                            Item ni = new Item(rule, 0);
                            if (!result.contains(ni)) { toAdd.add(ni); changed = true; }
                        }
                    }
                }
            }
            result.addAll(toAdd);
        }
        return result;
    }

    public Set<Item> gotoItems(Set<Item> items, String symbol) {
        Set<Item> moved = new LinkedHashSet<>();
        for (Item item : items)
            if (symbol.equals(item.symbolAfterDot())) moved.add(item.advance());
        return moved.isEmpty() ? moved : closure(moved);
    }

    public void buildDFA() {
        states.clear();
        Set<Item> startSet = new LinkedHashSet<>();
        startSet.add(new Item(rules.get(0), 0));
        states.add(new State(0, closure(startSet)));

        int i = 0;
        while (i < states.size()) {
            State current    = states.get(i);
            List<String> all = new ArrayList<>(terminals);
            all.addAll(nonTerminals);

            for (String symbol : all) {
                Set<Item> next = gotoItems(current.items, symbol);
                if (next.isEmpty()) continue;
                int existingId = findState(next);
                if (existingId == -1) {
                    State ns = new State(states.size(), next);
                    states.add(ns);
                    current.transitions.put(symbol, ns.id);
                } else {
                    current.transitions.put(symbol, existingId);
                }
            }
            i++;
        }
    }

    private int findState(Set<Item> items) {
        for (State s : states)
            if (s.items.equals(items)) return s.id;
        return -1;
    }

    public void buildTable() {
        actionTable.clear(); gotoTable.clear(); messages.clear();
        String augStart = rules.get(0).lhs;

        for (int i = 0; i < states.size(); i++) {
            actionTable.add(new LinkedHashMap<>());
            gotoTable.add(new LinkedHashMap<>());
        }

        for (State state : states) {
            for (Item item : state.items) {
                if (!item.isComplete()) {
                    String sym = item.symbolAfterDot();
                    if (terminals.contains(sym)) {
                        int target = state.transitions.getOrDefault(sym, -1);
                        if (target != -1) {
                            String action   = "s" + target;
                            String existing = actionTable.get(state.id).get(sym);
                            if (existing != null && !existing.equals(action))
                                messages.add("Conflict at state " + state.id + " on '" + sym + "': " + existing + " vs " + action);
                            else
                                actionTable.get(state.id).put(sym, action);
                        }
                    }
                } else {
                    if (item.rule.lhs.equals(augStart)) {
                        actionTable.get(state.id).put("$", "acc");
                    } else {
                        String action = "r" + item.rule.number;
                        for (String terminal : terminals) {
                            String existing = actionTable.get(state.id).get(terminal);
                            if (existing != null && !existing.equals(action))
                                messages.add("Conflict at state " + state.id + " on '" + terminal + "': " + existing + " vs " + action);
                            else
                                actionTable.get(state.id).put(terminal, action);
                        }
                    }
                }
            }

            for (String nt : nonTerminals) {
                int target = state.transitions.getOrDefault(nt, -1);
                if (target != -1)
                    gotoTable.get(state.id).put(nt, String.valueOf(target));
            }
        }
    }

    public boolean parseInput(String input) {
        String[] tokens = input.trim().split("\\s+");
        List<String> inputTokens = new ArrayList<>(Arrays.asList(tokens));
        inputTokens.add("$");

        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(0);
        int pos = 0;

        while (true) {
            int   state  = stack.peek();
            String token = inputTokens.get(pos);
            Map<String,String> aRow = actionTable.get(state);
            if (aRow == null) return false;
            String action = aRow.get(token);
            if (action == null) return false;

            if (action.equals("acc")) {
                return true;
            } else if (action.startsWith("s")) {
                int next = Integer.parseInt(action.substring(1));
                stack.push(next);
                pos++;
            } else if (action.startsWith("r")) {
                int ruleNum  = Integer.parseInt(action.substring(1));
                Rule rule    = rules.get(ruleNum);
                for (int i = 0; i < rule.rhs.length; i++) stack.pop();
                int top      = stack.peek();
                Map<String,String> gRow = gotoTable.get(top);
                if (gRow == null) return false;
                String gotoVal = gRow.get(rule.lhs);
                if (gotoVal == null) return false;
                stack.push(Integer.parseInt(gotoVal));
            } else {
                return false;
            }
        }
    }
}