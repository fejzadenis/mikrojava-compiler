package rs.ac.bg.etf.pp1;


import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.apache.log4j.Logger;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class SemanticAnalyzer extends VisitorAdaptor {
	
	
	
	private boolean errorDetected = false;
	Logger log = Logger.getLogger(getClass());
	private Obj currentProgam;
	private Struct currentType;
	private int constant;
	private Struct constantType;
	private Struct boolType = Tab.find("bool").getType();
	private Obj mainMethod;
	private Obj currentMethod;
	private Obj currentEnumObj;
	private int enumValue;
	private HashSet<Integer> usedEnumValues = new HashSet<>();
	private HashSet<Integer> usedCaseValues = new HashSet<>();
	private Struct currentEnum;
	private boolean returnHappened;
	private int forCounter = 0;
	private int switchCounter = 0;
	private int fpCounter = 0;
	int nVars;
	
	
	
	public void report_error(String message, SyntaxNode info) {
		errorDetected = true;
		StringBuilder msg = new StringBuilder(message);
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.error(msg.toString());
	}

	public void report_info(String message, SyntaxNode info) {
		StringBuilder msg = new StringBuilder(message); 
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.info(msg.toString());
	}
	

    
    
    public boolean passed(){
    	return !errorDetected;
    }
    
    @Override
    public void visit(ProgramName programName) {
    	currentProgam = Tab.insert(Obj.Prog, programName.getI1(), Tab.noType);
    	Tab.openScope();
    }
    
    @Override
    public void visit(Program program) {
    	nVars = Tab.currentScope().getnVars();
    	Tab.chainLocalSymbols(currentProgam);
    	Tab.closeScope();
    	currentProgam = null;
    	
    	if(mainMethod == null || mainMethod.getLevel() > 0 ||mainMethod.getType() != Tab.noType)
			report_error("Program nema adekvatnu main metodu", program);
    }
    
    @Override
	public void visit(ConDecl conDecl) {
		Obj conObj = Tab.find(conDecl.getI1());
		if(conObj != Tab.noObj) {
			report_error("Dvostruka definicija konstante: " + conDecl.getI1(), conDecl);
		}
		else {
			if(constantType.assignableTo(currentType)) {
				conObj = Tab.insert(Obj.Con, conDecl.getI1(), currentType);
				conObj.setAdr(constant);
			}
			else {
				report_error("Neadekvatna dodela konstanti: " + conDecl.getI1(), conDecl);
			}
		}
	}

    
    @Override
    public void visit(Type type) {
    	Obj typeObj = Tab.find(type.getI1());
    	if(typeObj == Tab.noObj) {
    		report_error("Nepostojeci tip podataka: " + type.getI1(),type);
    		type.struct = currentType = Tab.noType;
    	}
    	else if(typeObj.getKind() != Obj.Type) {
    		report_error("Neadekvatan tip podataka: " + type.getI1(),type);
    		type.struct = currentType = Tab.noType;
    	}
    	else 
    		type.struct = currentType = typeObj.getType();
    }
    
    @Override
    public void visit(Constant_number constant_number) {
    	constant = constant_number.getN1();
    	constantType = Tab.intType;
    }
    
    @Override
    public void visit(Constant_character constant_character) {
    	constant = constant_character.getC1();
    	constantType = Tab.charType;
    }
    
    @Override
    public void visit(Constant_boolean constant_boolean) {
    	constant = constant_boolean.getB1();
    	constantType = boolType;
    }
    
    @Override
    public void visit(VarDecl_var varDecl_var) {
        Obj varObj;

        if (currentMethod == null && currentEnumObj == null)
            varObj = Tab.find(varDecl_var.getI1());
        else
            varObj = Tab.currentScope().findSymbol(varDecl_var.getI1());

        if (varObj == null || varObj == Tab.noObj) {
            varObj = Tab.insert(Obj.Var, varDecl_var.getI1(), currentType);

            // 🔥 KLJUČNA LINIJA
            if (currentMethod != null)
                varObj.setFpPos(-1);

        } else {
            report_error("Dvostruka definicija promenljive: " + varDecl_var.getI1(), varDecl_var);
        }
    }

	
    @Override
    public void visit(VarDecl_array varDecl_array) {
        Obj varObj;

        if (currentMethod == null && currentEnumObj == null)
            varObj = Tab.find(varDecl_array.getI1());
        else
            varObj = Tab.currentScope().findSymbol(varDecl_array.getI1());

        if (varObj == null || varObj == Tab.noObj) {
            varObj = Tab.insert(
                Obj.Var,
                varDecl_array.getI1(),
                new Struct(Struct.Array, currentType)
            );

            
            if (currentMethod != null)
                varObj.setFpPos(-1);

        } else {
            report_error("Dvostruka definicija promenljive: " + varDecl_array.getI1(), varDecl_array);
        }
    }


    
    @Override
    public void visit(VoidMethodAndName voidMethodAndName) {
    	voidMethodAndName.obj = currentMethod = Tab.insert(Obj.Meth, voidMethodAndName.getI1(), Tab.noType);
    	Tab.openScope();
    	fpCounter = 0; 
    	if(voidMethodAndName.getI1().equalsIgnoreCase("main"))
    		mainMethod = currentMethod;
    	
    }
    
    @Override
    public void visit(TypeMethodAndName typeMethodAndName) {
    	typeMethodAndName.obj = currentMethod = Tab.insert(Obj.Meth, typeMethodAndName.getI2(), currentType);
    	Tab.openScope();
    	fpCounter = 0; 
    	
    }
    
    @Override
    public void visit(MethodDecl methodDecl) {
    	Tab.chainLocalSymbols(currentMethod);
    	Tab.closeScope();
    	
    	if(currentMethod.getType() != Tab.noType && !returnHappened)
    		report_error("Nema iskaza return za funkciju: "+ currentMethod.getName(),methodDecl);
    	currentMethod = null;
    	returnHappened = false;
    }
    
    
    @Override
    public void visit(FormPar_var formPar_var) {
    	Obj varObj = null;
    	if(currentMethod == null) {
    		report_error("Dvostruka definicija promenljive: ", formPar_var);
    	}
    	else {
    		varObj = Tab.currentScope().findSymbol(formPar_var.getI2());
    	}

    	if(varObj == null || varObj == Tab.noObj) {
    		varObj = Tab.insert(Obj.Var, formPar_var.getI2(), currentType);
    		varObj.setFpPos(fpCounter++); 
    		currentMethod.setLevel(currentMethod.getLevel()+1);
    	}
    	else {
    		report_error("Dvostruka definicija form. parametra: " + formPar_var.getI2(),formPar_var);
    	}

    }
    private List<Struct> getFormalParamTypes(Obj method) {
        List<Obj> fps = new ArrayList<>();

        for (Obj o : method.getLocalSymbols()) {
            if (o.getKind() == Obj.Var && o.getFpPos() >= 0) {
                fps.add(o);
            }
        }

        fps.sort((a, b) -> Integer.compare(a.getFpPos(), b.getFpPos()));

        List<Struct> types = new ArrayList<>();
        for (Obj o : fps) types.add(o.getType());

        return types;
    }

    
    
    @Override
    public void visit(FormPar_array formPar_array) {
    	Obj varObj = null;
    	if(currentMethod == null) {
    		varObj = Tab.find(formPar_array.getI2());    	}
    	else {
    		varObj = Tab.currentScope().findSymbol(formPar_array.getI2());
    	}
    	if(varObj == null || varObj == Tab.noObj) {
    		varObj = Tab.insert(Obj.Var, formPar_array.getI2(), new Struct(Struct.Array, currentType));
    		varObj.setFpPos(fpCounter++); 
    		currentMethod.setLevel(currentMethod.getLevel()+1);
    	}
    	else {
    		report_error("Dvostruka definicija form parametra: " + formPar_array.getI2(),formPar_array);
    	}

    }
    
    
    @Override
    public void visit(EnumName enumName) {
        Obj enumObj = Tab.find(enumName.getI1());
        if(enumObj != Tab.noObj) {
            report_error("Dvostruka definicija enuma: " + enumName.getI1(), enumName);
            currentEnum = Tab.noType;
            currentEnumObj = null;
            return;
        }

        currentEnum = new Struct(Struct.Enum);
        currentEnumObj = Tab.insert(Obj.Type, enumName.getI1(), currentEnum);

        enumValue = 0;
        usedEnumValues.clear();

        Tab.openScope();
    }


    @Override
    public void visit(EnumValue enumValueNode) {
        enumValue = enumValueNode.getN1();
    }
    
    @Override
    public void visit(EnumItem enumItem) {
        String name = enumItem.getI1();

        if(Tab.currentScope().findSymbol(name) != null) {
            report_error("Dvostruka konstanta u enumu: " + name, enumItem);
            return;
        }

        if(usedEnumValues.contains(enumValue)) {
            report_error("Enum vrednost vec postoji: " + enumValue, enumItem);
            return;
        }

        Obj con = Tab.insert(Obj.Con, name, Tab.intType);
        con.setAdr(enumValue);

        usedEnumValues.add(enumValue);
        enumValue++; // autoinkrement
    }
    
    @Override
    public void visit(EnumDecl enumDecl) {
        Tab.chainLocalSymbols(currentEnumObj);
        Tab.closeScope();
        currentEnum = null;
        currentEnumObj = null;
    }
    
    
    /* Konteksni uslovi*/
    
    @Override
    public void visit(FactorSub_c factorSub_c) {
    	factorSub_c.struct = Tab.charType;
    }
    
    @Override
    public void visit(FactorSub_n factorSub_n) {
    	factorSub_n.struct = Tab.intType;
    }
    
    @Override
    public void visit(FactorSub_b factorSub_b) {
    	factorSub_b.struct = boolType;
    }
    
    @Override
    public void visit(Factor factor) {
    	if(factor.getUnary() instanceof Unary_m) {
    		if(factor.getFactorSub().struct.equals(Tab.intType))
    			factor.struct = Tab.intType;
    		else {
    			report_error("Negacija neintegera: " , factor);
    		}
    	}
    	else {
    		factor.struct = factor.getFactorSub().struct;
    	}
    }
    
    @Override
    public void visit(FactorSub_var factorSub_var) {

        Struct t = factorSub_var.getDesignator().obj.getType();

        if (t.getKind() == Struct.Array &&
        	factorSub_var.getDesignator() instanceof Designator_length) {

        	factorSub_var.struct = Tab.intType;   // length je int
        }
        else if (t.getKind() == Struct.Enum) {
        	factorSub_var.struct = Tab.intType;
        }
        else {
        	factorSub_var.struct = t;
        }
    }

    
    @Override
    public void visit(Designator_var designator_var) {
    	Obj varObj = Tab.find(designator_var.getName());
    	if(varObj == Tab.noObj) {
    		report_error("Pristup nedefinisanoj promenljivoj: " + designator_var.getName(), designator_var);
    		designator_var.obj = Tab.noObj;
    	}
    	else if(varObj.getKind() != Obj.Var && varObj.getKind() != Obj.Con && varObj.getKind() != Obj.Meth ) {
    		report_error("Neadekvatna promenljiva: " + designator_var.getName(), designator_var);
    		designator_var.obj = Tab.noObj;
    	}
    	else {
    		designator_var.obj = varObj;
    		report_info(
    	            "Pristup simbolu: " +
    	            varObj.getName() +
    	            " [Kind: " + varObj.getKind() + "]",
    	            designator_var
    	        );
    	}
    }
    
    @Override
    public void visit(DesignatorArrayName designatorArrayName) {
    	Obj arrObj = Tab.find(designatorArrayName.getI1());
    	if(arrObj == Tab.noObj) {
    		report_error("Pristup nedefinisanoj promenljivoj niza: " + designatorArrayName.getI1(), designatorArrayName);
    		designatorArrayName.obj = Tab.noObj;
    	}
    	else if(arrObj.getKind() != Obj.Var || arrObj.getType().getKind() != Struct.Array) {
    		report_error("Neadekvatna promenljiva niza: " + designatorArrayName.getI1(), designatorArrayName);
    		designatorArrayName.obj = Tab.noObj;
    	}
    	else {
    		designatorArrayName.obj = arrObj;
    	}
    }
    
    @Override
    public void visit(Designator_elem designator_elem) {
    	Obj arrObj = designator_elem.getDesignatorArrayName().obj;
    	if (arrObj == Tab.noObj) {
    		designator_elem.obj = Tab.noObj;
    	}
    	else if(!designator_elem.getExpr().struct.equals(Tab.intType) || designator_elem.getExpr().struct.getKind() == Struct.Enum) {
    		report_error("Indeksiranje s necim sta nije int: ", designator_elem);
    		designator_elem.obj = Tab.noObj;
    	}
    	else {
    		designator_elem.obj = new Obj(Obj.Elem, arrObj.getName()+"[$]", arrObj.getType().getElemType());
    		report_info("Pristup elementu niza: "+ arrObj.getName() + "[Kind: " + designator_elem.obj.getKind() + "]",designator_elem);
    	}
    }
    
    @Override
    public void visit(FactorSub_new_array factorSub_new_array) {
    	if(!factorSub_new_array.getExpr().struct.equals(Tab.intType)) {
    		report_error("Niz nije int tipa: ", factorSub_new_array);
    		factorSub_new_array.struct = Tab.noType;
    	}
    	else {
    		factorSub_new_array.struct = new Struct(Struct.Array, currentType);
    	}
    }

    
    @Override
    public void visit(FactorSub_expr factorSub_expr) {
    	factorSub_expr.struct = factorSub_expr.getExpr().struct;
    }
    
    
    
    @Override
    public void visit(FactorSub_new_type factorSub_new_type) {
    	factorSub_new_type.struct = new Struct(Struct.Class, currentType.getMembersTable());
    }
    
    
    @Override
    public void visit(FactorSub_func factorSub_func) {
    	if(factorSub_func.getDesignator().obj.getKind() != Obj.Meth) {
    		report_error("Poziv neadekvatne metode : " + factorSub_func.getDesignator().obj.getName(),factorSub_func);
    		factorSub_func.struct = Tab.noType;
    	}
    	else {
    		factorSub_func.struct = factorSub_func.getDesignator().obj.getType();
    		
    		report_info(
    	            "Poziv metode: " +
    	            factorSub_func.getDesignator().obj.getName() +
    	            " [Kind: " +
    	            factorSub_func.getDesignator().obj.getKind() + "]",
    	            factorSub_func
    	        );

    		
    		List<Struct> fpList = getFormalParamTypes(
    			    factorSub_func.getDesignator().obj
    			);
    		ActParCounter apc = new ActParCounter();
    		factorSub_func.getActParList().traverseBottomUp(apc);
    		List<Struct> apList = apc.finalActParList;
    		
    		
    		try {
    			if(fpList.size() != apList.size()) {
    				throw new Exception("Greska broj");
    			}
    			for(int i = 0 ; i < fpList.size() ; i++) {
    				Struct fps = fpList.get(i);
    				Struct aps = apList.get(i);
    				
    				if(!aps.assignableTo(fps)) {
    					throw new Exception("Greska tip");
    				}
    			}
    		}
    		catch (Exception e) {
    			report_error("[" + e.getMessage() + "] Nekompatibilni parametri za poziv metode: " + factorSub_func.getDesignator().obj.getName(),factorSub_func);
			}	
        		
        	}
    	}
    	   	
    
    @Override
    public void visit(MulopFactorList_factor mulopFactorList_factor) {
    	mulopFactorList_factor.struct = mulopFactorList_factor.getFactor().struct;
    }
    
    @Override
    public void visit(MulopFactorList_mulop mulopFactorList_mulop) {
    	Struct left = mulopFactorList_mulop.getMulopFactorList().struct;
    	Struct right = mulopFactorList_mulop.getFactor().struct;
    	if((left.equals(Tab.intType) || left.getKind() == Struct.Enum) && right.equals(Tab.intType)) {
    		mulopFactorList_mulop.struct = Tab.intType;
    	}
    	else {
    		report_error("Mnozenje neintegera: ", mulopFactorList_mulop);
    		mulopFactorList_mulop.struct = Tab.noType;
    	}
    }
    
    @Override
    public void visit(Term term) {
    	term.struct = term.getMulopFactorList().struct;
    }
    
    
    @Override
    public void visit(AddopTermList_term addopTermList_term) {
    	addopTermList_term.struct = addopTermList_term.getTerm().struct;
    }
    
    @Override
    public void visit(AddopTermList_add addopTermList_add) {
    	Struct left = addopTermList_add.getAddopTermList().struct;
    	Struct right = addopTermList_add.getTerm().struct;
    	if((left.equals(Tab.intType) || left.getKind() == Struct.Enum) && right.equals(Tab.intType)) {
    		addopTermList_add.struct = Tab.intType;
    	}
    	else {
    		report_error("Sabiranje neintegera: ", addopTermList_add);
    		addopTermList_add.struct = Tab.noType;
    	}
    }
    
    
    
    
    @Override
    public void visit(ExprNoTernary exprNoTernary) {
    	exprNoTernary.struct = exprNoTernary.getAddopTermList().struct;
    }
    
    @Override
    public void visit(ExprTern exprTern) {
        exprTern.struct = exprTern.getExprNoTernary().struct;
    }
    
    @Override
    public void visit(ExprTernary exprTernary) {
        Struct condType = exprTernary.getCondition().struct;
        Struct thenType = exprTernary.getExpr().struct;
        Struct elseType = exprTernary.getExpr1().struct;

        // uslov mora biti bool
        if (!condType.equals(boolType)) {
            report_error("Uslov u ternarnom operatoru mora biti bool", exprTernary);
            exprTernary.struct = Tab.noType;
            return;
        }

        // DRUGI I TREĆI IZRAZ MORAJU BITI ISTOG TIPA
        if (!thenType.equals(elseType)) {
            report_error("Tipovi u ternarnom operatoru moraju biti isti", exprTernary);
            exprTernary.struct = Tab.noType;
            return;
        }

        // rezultat je tog tipa
        exprTernary.struct = thenType;
    }

    
    
    
    @Override 
    public void visit(DesignatorStatement_assign designatorStatement_assign) {
    	int kind = designatorStatement_assign.getDesignator().obj.getKind();
    	if(kind != Obj.Var && kind != Obj.Elem && kind != Obj.Fld) {
    		report_error("Nepravilna dodjela" + designatorStatement_assign.getDesignator().obj.getName(),designatorStatement_assign);
    	}
    	Struct dst = designatorStatement_assign.getDesignator().obj.getType();
    	Struct src = designatorStatement_assign.getExpr().struct;

    	// enum = enumConst (int)
    	if (dst.getKind() == Struct.Enum && src.equals(Tab.intType)) {
    	    return;
    	}

    	if (!src.assignableTo(dst)) {
    	    report_error("Nepravilna dodjela u promjenljivu: " +
    	        designatorStatement_assign.getDesignator().obj.getName(),
    	        designatorStatement_assign);
    	}

    }
    
    
    
    @Override 
    public void visit(DesignatorStatement_inc designatorStatement_inc) {
    	int kind = designatorStatement_inc.getDesignator().obj.getKind();
    	if(kind != Obj.Var && kind != Obj.Elem && kind != Obj.Fld) {
    		report_error("Nepravilna inkrementacija" + designatorStatement_inc.getDesignator().obj.getName(),designatorStatement_inc);
    	}
    	else if(!designatorStatement_inc.getDesignator().obj.getType().equals(Tab.intType)){
    		report_error("Inkrement neintegera: " + designatorStatement_inc.getDesignator().obj.getName(),designatorStatement_inc);
    	}
    }
    
    @Override 
    public void visit(DesignatorStatement_dec designatorStatement_dec) {
    	int kind = designatorStatement_dec.getDesignator().obj.getKind();
    	if(kind != Obj.Var && kind != Obj.Elem && kind != Obj.Fld) {
    		report_error("Nepravilna dekrementacija" + designatorStatement_dec.getDesignator().obj.getName(),designatorStatement_dec);
    	}
    	else if(!designatorStatement_dec.getDesignator().obj.getType().equals(Tab.intType)){
    		report_error("Dekrement neintegera: " + designatorStatement_dec.getDesignator().obj.getName(),designatorStatement_dec);
    	}
    }
    
    @Override
    public void visit(Designator_enumConst d) {

        // 1. Prvi ident mora biti enum tip
        Obj enumObj = Tab.find(d.getI1());
        if (enumObj == Tab.noObj || enumObj.getKind() != Obj.Type
                || enumObj.getType().getKind() != Struct.Enum) {
            report_error("Identifikator nije enum: " + d.getI1(), d);
            d.obj = Tab.noObj;
            return;
        }
        


        // 2. Enum konstante su LOKALNI simboli enumObj
        Obj con = enumObj.getLocalSymbols().stream()
                .filter(o -> o.getName().equals(d.getI2()))
                .findFirst()
                .orElse(null);

        if (con == null || con.getKind() != Obj.Con) {
            report_error("Nepostojeca enum konstanta: " + d.getI2(), d);
            d.obj = Tab.noObj;
            return;
        }
        
        report_info(
        	    "Pristup enum konstanti: " +
        	    con.getName() +
        	    " [Kind: " + con.getKind() + "]",
        	    d
        	);

        // 3. Enum konstanta je int
        d.obj = con;
    }

    
    
    @Override 
    public void visit(StatementRead statementRead) {
    	int kind = statementRead.getDesignator().obj.getKind();
    	if(kind != Obj.Var && kind != Obj.Elem && kind != Obj.Fld) {
    		report_error("Citanje neadkevkatne promen." + statementRead.getDesignator().obj.getName(),statementRead);
    	}
    	else if(!statementRead.getDesignator().obj.getType().equals(Tab.intType) && !statementRead.getDesignator().obj.getType().equals(Tab.charType) && !statementRead.getDesignator().obj.getType().equals(boolType)){
    		report_error("Citanje nechara,nebool,neint : " + statementRead.getDesignator().obj.getName(),statementRead);
    	}
    }
    
    
    @Override 
    public void visit(StatementPrint statementPrint) {
    	Struct type = statementPrint.getExpr().struct;
    	if(!type.equals(Tab.intType) && !type.equals(Tab.charType) && !type.equals(boolType)) {
    		report_error("Print nechara,nebool,neint : " ,statementPrint);
    	}
    }
    
    @Override 
    public void visit(StatementPrintMore statementPrintMore) {
    	Struct type = statementPrintMore.getExpr().struct;
    	if(!type.equals(Tab.intType) && !type.equals(Tab.charType) && !type.equals(boolType)) {
    		report_error("Print nechara,nebool,neint : " ,statementPrintMore);
    	}
    }
    
    
    @Override 
    public void visit(StatementReturnExpression statementReturnExpression) {
    	returnHappened = true;
    	if(!currentMethod.getType().equals(statementReturnExpression.getExpr().struct)) {
    		report_error("Nepravilan return unutar metode: " + currentMethod.getName(),statementReturnExpression);
    	}
    }
    
    @Override 
    public void visit(StatementReturn statementReturn) {
    	returnHappened = true;
    	if(currentMethod.getType() != Tab.noType) {
    		report_error("Nepravilan return unutar metode: " + currentMethod.getName(),statementReturn);
    	}
    }
    
    @Override 
    public void visit(DesignatorStatement_func designatorStatement_func) {
    	if(designatorStatement_func.getDesignator().obj.getKind() != Obj.Meth) {
    		report_error("Poziv neadekvatne metode : " + designatorStatement_func.getDesignator().obj.getName(),designatorStatement_func);
    	}
    	else {
    		report_info(
    	            "Poziv metode: " +
    	            		designatorStatement_func.getDesignator().obj.getName() +
    	            " [Kind: " + designatorStatement_func.getDesignator().obj.getKind() + "]",
    	            designatorStatement_func
    	        );
    		
    		List<Struct> fpList = getFormalParamTypes(
    				designatorStatement_func.getDesignator().obj
    			);
    		ActParCounter apc = new ActParCounter();
    		designatorStatement_func.getActParList().traverseBottomUp(apc);
    		List<Struct> apList = apc.finalActParList;
    		
    		
    		try {
    			if(fpList.size() != apList.size()) {
    				throw new Exception("Greska broj");
    			}
    			for(int i = 0 ; i < fpList.size() ; i++) {
    				Struct fps = fpList.get(i);
    				Struct aps = apList.get(i);
    				
    				if(!aps.assignableTo(fps)) {
    					throw new Exception("Greska tip");
    				}
    			}
    		}
    		catch (Exception e) {
    			report_error("[" + e.getMessage() + "] Nekompatibilni parametri za poziv metode: " + designatorStatement_func.getDesignator().obj.getName(),designatorStatement_func);
			}
    		
    	}
    	
    }
    
    @Override 
    public void visit(ForStart forStart) {
    	forCounter++;
    }
    
    @Override
    public void visit(StatementFor statementFor) {
    	forCounter--;
    }
    
    @Override 
    public void visit(StatementBreak statementBreak) {
        if (forCounter == 0 && switchCounter == 0) {
            report_error("Break van for petlje i switch iskaza", statementBreak);
        }
    }

    
    @Override 
    public void visit(StatementContinue statementContinue) {
        if (forCounter == 0) {
            report_error("Continue van for petlje", statementContinue);
        }
    }


    
    

	@Override
	public void visit(SwitchStart switchStart) {
	    switchCounter++;
	    usedCaseValues.clear();
	}
	
	@Override
	public void visit(StatementSwitch statementSwitch) {
		if(!statementSwitch.getExpr().struct.equals(Tab.intType)) {
			report_error("Izraz u switch iskazu mora biti tipa int", statementSwitch);
		}
	    switchCounter--;
	}
    
	@Override
	public void visit(CaseLabel caseLabel) {
	    int value = caseLabel.getN1();

	    if (usedCaseValues.contains(value)) {
	        report_error("Duplirana case konstanta u switch iskazu: " + value, caseLabel);
	    } else {
	        usedCaseValues.add(value);
	    }
	}
	
	@Override
	public void visit(RelExpr relExpr) {
	    relExpr.struct = relExpr.getExprNoTernary().struct;
	}

	
	
	@Override
	public void visit(CondFact_expr condFact_expr) {
		if(!condFact_expr.getRelExpr().struct.equals(boolType)) {
			report_error("Logicki operand nije boolean: " ,condFact_expr);
			condFact_expr.struct = Tab.noType;
		}
		else {
			condFact_expr.struct = boolType;
		}
	}
	
	@Override
	public void visit(CondFact_expr_r_expr condFact_expr_r_expr) {
		Struct left = condFact_expr_r_expr.getRelExpr().struct;
		Struct right = condFact_expr_r_expr.getRelExpr1().struct;
		if(left.compatibleWith(right)) {
			if(left.isRefType() || right.isRefType()) {
				if(condFact_expr_r_expr.getRelop() instanceof Relop_eq || condFact_expr_r_expr.getRelop() instanceof Relop_ne) {
					condFact_expr_r_expr.struct = boolType;
				}
				else {
					report_error("Poredjenje sa neadekvatnim opretorom: " ,condFact_expr_r_expr);
					condFact_expr_r_expr.struct = Tab.noType;
				}
			}
			else
				condFact_expr_r_expr.struct = boolType;
			
		}
		else {
			report_error("Logicki operandi nisu kompatibilni: " ,condFact_expr_r_expr);
			condFact_expr_r_expr.struct = Tab.noType;
		}
	}
	
	
	@Override
	public void visit(CondFactList_cf condFactList_cf) {
		condFactList_cf.struct = condFactList_cf.getCondFact().struct;
	}
	
	
	
	@Override
	public void visit(CondFactList_and condFactList_and) {
		Struct left = condFactList_and.getCondFactList().struct;
		Struct right = condFactList_and.getCondFact().struct;
		if(left.equals(boolType) && right.equals(boolType)) {
			condFactList_and.struct = boolType;
		}
		else {
			report_error("AND operandi nisu boolean: " , condFactList_and);
			condFactList_and.struct = Tab.noType;
		}
	}
    
    @Override
    public void visit(CondTerm condTerm) {
    	condTerm.struct = condTerm.getCondFactList().struct;
    }
    
    
    @Override
	public void visit(CondTermList_ct condTermList_ct) {
    	condTermList_ct.struct = condTermList_ct.getCondTerm().struct;
	}
	
	
	
	@Override
	public void visit(CondTermList_or condTermList_or) {
		Struct left = condTermList_or.getCondTermList().struct;
		Struct right = condTermList_or.getCondTerm().struct;
		if(left.equals(boolType) && right.equals(boolType)) {
			condTermList_or.struct = boolType;
		}
		else {
			report_error("OR operandi nisu boolean: " , condTermList_or);
			condTermList_or.struct = Tab.noType;
		}
	}
    
    @Override
    public void visit(Condition condition) {
    	condition.struct = condition.getCondTermList().struct;
    	if(!condition.struct.equals(boolType)) {
    		report_error("Uslov nije bool: " , condition);
    	}
    }
    
    @Override
    public void visit(Designator_length d) {

        Obj arr = Tab.find(d.getI1());

        if (arr == Tab.noObj) {
            report_error("Nedefinisan niz: " + d.getI1(), d);
            d.obj = Tab.noObj;
            return;
        }

        if (arr.getType().getKind() != Struct.Array) {
            report_error("length se moze koristiti samo nad nizom", d);
            d.obj = Tab.noObj;
            return;
        }

        // 🔥 KLJUČNO
        d.obj = arr;   // zadrži originalni niz
    }



    
    


    
}
