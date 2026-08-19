// generated with ast extension for cup
// version 0.8
// 17/1/2026 19:29:34


package rs.ac.bg.etf.pp1.ast;

public class ActParList_e extends ActParList {

    private ActParListStart ActParListStart;

    public ActParList_e (ActParListStart ActParListStart) {
        this.ActParListStart=ActParListStart;
        if(ActParListStart!=null) ActParListStart.setParent(this);
    }

    public ActParListStart getActParListStart() {
        return ActParListStart;
    }

    public void setActParListStart(ActParListStart ActParListStart) {
        this.ActParListStart=ActParListStart;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(ActParListStart!=null) ActParListStart.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(ActParListStart!=null) ActParListStart.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(ActParListStart!=null) ActParListStart.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("ActParList_e(\n");

        if(ActParListStart!=null)
            buffer.append(ActParListStart.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [ActParList_e]");
        return buffer.toString();
    }
}
