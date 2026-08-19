// generated with ast extension for cup
// version 0.8
// 17/1/2026 19:29:34


package rs.ac.bg.etf.pp1.ast;

public class ExprTern extends Expr {

    private ExprNoTernary ExprNoTernary;

    public ExprTern (ExprNoTernary ExprNoTernary) {
        this.ExprNoTernary=ExprNoTernary;
        if(ExprNoTernary!=null) ExprNoTernary.setParent(this);
    }

    public ExprNoTernary getExprNoTernary() {
        return ExprNoTernary;
    }

    public void setExprNoTernary(ExprNoTernary ExprNoTernary) {
        this.ExprNoTernary=ExprNoTernary;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(ExprNoTernary!=null) ExprNoTernary.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(ExprNoTernary!=null) ExprNoTernary.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(ExprNoTernary!=null) ExprNoTernary.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("ExprTern(\n");

        if(ExprNoTernary!=null)
            buffer.append(ExprNoTernary.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [ExprTern]");
        return buffer.toString();
    }
}
