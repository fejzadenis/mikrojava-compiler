// generated with ast extension for cup
// version 0.8
// 17/1/2026 19:29:34


package rs.ac.bg.etf.pp1.ast;

public class EnumItem implements SyntaxNode {

    private SyntaxNode parent;
    private int line;
    private String I1;
    private EnumValueOpt EnumValueOpt;

    public EnumItem (String I1, EnumValueOpt EnumValueOpt) {
        this.I1=I1;
        this.EnumValueOpt=EnumValueOpt;
        if(EnumValueOpt!=null) EnumValueOpt.setParent(this);
    }

    public String getI1() {
        return I1;
    }

    public void setI1(String I1) {
        this.I1=I1;
    }

    public EnumValueOpt getEnumValueOpt() {
        return EnumValueOpt;
    }

    public void setEnumValueOpt(EnumValueOpt EnumValueOpt) {
        this.EnumValueOpt=EnumValueOpt;
    }

    public SyntaxNode getParent() {
        return parent;
    }

    public void setParent(SyntaxNode parent) {
        this.parent=parent;
    }

    public int getLine() {
        return line;
    }

    public void setLine(int line) {
        this.line=line;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(EnumValueOpt!=null) EnumValueOpt.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(EnumValueOpt!=null) EnumValueOpt.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(EnumValueOpt!=null) EnumValueOpt.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("EnumItem(\n");

        buffer.append(" "+tab+I1);
        buffer.append("\n");

        if(EnumValueOpt!=null)
            buffer.append(EnumValueOpt.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [EnumItem]");
        return buffer.toString();
    }
}
