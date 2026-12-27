package portfolio.css;

/** Anything that can stand inside a rule: a declaration or another rule. */
public sealed interface Part permits Declaration, Rule {
}
