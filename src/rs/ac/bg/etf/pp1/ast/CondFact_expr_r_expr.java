// generated with ast extension for cup
// version 0.8
// 17/1/2026 19:29:34


package rs.ac.bg.etf.pp1.ast;

public class CondFact_expr_r_expr extends CondFact {

    private RelExpr RelExpr;
    private Relop Relop;
    private RelExpr RelExpr1;

    public CondFact_expr_r_expr (RelExpr RelExpr, Relop Relop, RelExpr RelExpr1) {
        this.RelExpr=RelExpr;
        if(RelExpr!=null) RelExpr.setParent(this);
        this.Relop=Relop;
        if(Relop!=null) Relop.setParent(this);
        this.RelExpr1=RelExpr1;
        if(RelExpr1!=null) RelExpr1.setParent(this);
    }

    public RelExpr getRelExpr() {
        return RelExpr;
    }

    public void setRelExpr(RelExpr RelExpr) {
        this.RelExpr=RelExpr;
    }

    public Relop getRelop() {
        return Relop;
    }

    public void setRelop(Relop Relop) {
        this.Relop=Relop;
    }

    public RelExpr getRelExpr1() {
        return RelExpr1;
    }

    public void setRelExpr1(RelExpr RelExpr1) {
        this.RelExpr1=RelExpr1;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(RelExpr!=null) RelExpr.accept(visitor);
        if(Relop!=null) Relop.accept(visitor);
        if(RelExpr1!=null) RelExpr1.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(RelExpr!=null) RelExpr.traverseTopDown(visitor);
        if(Relop!=null) Relop.traverseTopDown(visitor);
        if(RelExpr1!=null) RelExpr1.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(RelExpr!=null) RelExpr.traverseBottomUp(visitor);
        if(Relop!=null) Relop.traverseBottomUp(visitor);
        if(RelExpr1!=null) RelExpr1.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("CondFact_expr_r_expr(\n");

        if(RelExpr!=null)
            buffer.append(RelExpr.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Relop!=null)
            buffer.append(Relop.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(RelExpr1!=null)
            buffer.append(RelExpr1.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [CondFact_expr_r_expr]");
        return buffer.toString();
    }
}
