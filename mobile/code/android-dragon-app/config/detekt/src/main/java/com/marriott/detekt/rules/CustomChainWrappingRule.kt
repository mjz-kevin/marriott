package com.marriott.detekt.rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.com.intellij.lang.ASTNode
import org.jetbrains.kotlin.com.intellij.psi.PsiElement
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtBinaryExpression
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtQualifiedExpression

class CustomChainWrappingRule(config: Config) : Rule(config) {

    override val issue = Issue(
        id = "CustomChainWrapping",
        description = "remove (|| and &&) check",
        severity = Severity.CodeSmell,
        debt = Debt.TWENTY_MINS,
    )

    override fun visitQualifiedExpression(expression: KtQualifiedExpression) {
        super.visitQualifiedExpression(expression)

        if (expression.selectorExpression is KtCallExpression) {
            var receiver: KtQualifiedExpression? = expression
            do {
                receiver?.operationTokenNode?.checkNextLineQualifiedTokens()
                receiver = receiver?.receiverExpression as? KtQualifiedExpression
            } while (receiver != null)
        }
    }

    override fun visitBinaryExpression(expression: KtBinaryExpression) {
        super.visitBinaryExpression(expression)

        if (expression.operationToken == KtTokens.ELVIS) {
            expression.operationReference.node.checkNextLineTokens()
        }
    }

    fun ASTNode.findNextNonWhiteSpaceNode(): ASTNode? {
        var currentNode = this.treeNext
        while (currentNode != null && currentNode.isWhiteSpaceNode()) {
            currentNode = currentNode.treeNext
        }

        return currentNode
    }

    fun ASTNode.getNodeLineNumber() =
        this.psi.containingFile.viewProvider.document.getLineNumber(this.startOffset) + 1

    fun ASTNode.isQualifiedOperation() =
        this.elementType == KtTokens.DOT || this.elementType == KtTokens.SAFE_ACCESS

    fun ASTNode.checkNextLineQualifiedTokens() {
        if (this.isQualifiedOperation() && this.treeNext.isWhiteSpaceNode()) {
            this.reportNextLineIssue()
        }
    }

    fun ASTNode.checkNextLineTokens() {
        val nextNode = this.findNextNonWhiteSpaceNode()
        val currentLine = this.getNodeLineNumber()
        val nextLine = nextNode?.getNodeLineNumber() ?: -1

        if (nextLine != currentLine) {
            this.reportNextLineIssue()
        }
    }

    fun ASTNode.isWhiteSpaceNode() =
        this.elementType == KtTokens.WHITE_SPACE || this.text.isBlank()

    fun ASTNode.reportNextLineIssue() {
        report(this.psi, "Line must not end with '${this.text}'")
    }

    private fun report(element: PsiElement, message: String) {
        report(CodeSmell(issue, Entity.from(element), message))
    }
}
