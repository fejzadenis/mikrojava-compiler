package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;

public class CodeGenerator extends VisitorAdaptor {
	
	public CodeGenerator() {

	    // chr i ord funkcije
	    Tab.chrObj.setAdr(Code.pc);
	    Tab.ordObj.setAdr(Code.pc);

	    Code.put(Code.enter);
	    Code.put(1);   // broj formalnih parametara
	    Code.put(1);   // broj lokalnih promenljivih

	    Code.put(Code.load_n + 0); // vrati prvi parametar

	    Code.put(Code.exit);
	    Code.put(Code.return_);

	    // len funkcija
	    Tab.lenObj.setAdr(Code.pc);

	    Code.put(Code.enter);
	    Code.put(1);   // 1 parametar
	    Code.put(1);   // 1 lokalna

	    Code.put(Code.load_n + 0); // učitaj niz
	    Code.put(Code.arraylength);

	    Code.put(Code.exit);
	    Code.put(Code.return_);
	}

	
	
	private int mainPC;
	
	public int getMainPc() {
		return this.mainPC;
	}

	@Override
	public void visit(VoidMethodAndName voidMethodAndName) {
		voidMethodAndName.obj.setAdr(Code.pc);
		if(voidMethodAndName.getI1().equalsIgnoreCase("main")) {
			this.mainPC = Code.pc;
		}
		Code.put(Code.enter);
		Code.put(voidMethodAndName.obj.getLevel());
		Code.put(voidMethodAndName.obj.getLocalSymbols().size());
	}
	
	@Override
	public void visit(TypeMethodAndName typeMethodAndName) {
		typeMethodAndName.obj.setAdr(Code.pc);
		if(typeMethodAndName.getI2().equalsIgnoreCase("main")) {
			this.mainPC = Code.pc;
		}
		Code.put(Code.enter);
		Code.put(typeMethodAndName.obj.getLevel());
		Code.put(typeMethodAndName.obj.getLocalSymbols().size());
	}
	
	@Override
	public void visit(MethodDecl methodDecl) {
		Code.put(Code.exit);
		Code.put(Code.return_);
		
	}
	
	
	
	@Override
	public void visit(StatementPrint statementPrint) {
		Code.loadConst(0);
		if(statementPrint.getExpr().struct.equals(Tab.charType))
			Code.put(Code.bprint);
		else 
			Code.put(Code.print);
	
	}
	
	@Override
	public void visit(StatementPrintMore statementPrintMore) {
		Code.loadConst(statementPrintMore.getN2());
		if(statementPrintMore.getExpr().struct.equals(Tab.charType))
			Code.put(Code.bprint);
		else 
			Code.put(Code.print);
	
	}
	
	
	
	
	@Override
	public void visit(FactorSub_n factorSub_n) {
		Code.loadConst(factorSub_n.getN());
	}
	
	@Override
	public void visit(FactorSub_b factorSub_b) {
		Code.loadConst(factorSub_b.getB());
	}
	
	@Override
	public void visit(FactorSub_c factorSub_c) {
		Code.loadConst(factorSub_c.getC());
	}
	
	
	@Override
	public void visit(AddopTermList_add addopTermList_add) {
		if(addopTermList_add.getAddop() instanceof Addop_plus) {
			Code.put(Code.add);
		}
		else if(addopTermList_add.getAddop() instanceof Addop_minus) {
			Code.put(Code.sub);
		}
	}
	
	
	@Override
	public void visit(MulopFactorList_mulop mulopFactorList_mulop) {
		if(mulopFactorList_mulop.getMulop() instanceof Mulop_mul) {
			Code.put(Code.mul);
		}
		else if(mulopFactorList_mulop.getMulop() instanceof Mulop_div) {
			Code.put(Code.div);
		}
		else if(mulopFactorList_mulop.getMulop() instanceof Mulop_rem) {
			Code.put(Code.rem);
		}
	}
	
	
	@Override
	public void visit(FactorSub_var f) {

	    if (!(f.getDesignator() instanceof Designator_length)) {
	        Code.load(f.getDesignator().obj);
	    }
	}
	
	
	@Override
	public void visit(DesignatorArrayName designatorArrayName) {
		Code.load(designatorArrayName.obj);
	}
	
	
	@Override
	public void visit(Designator_length d) {
	    Code.load(d.obj);        // učita pravi niz
	    Code.put(Code.arraylength);
	}




	
	@Override
	public void visit(DesignatorStatement_assign designatorStatement_assign) {
		Code.store(designatorStatement_assign.getDesignator().obj);
	}
	
	@Override
	public void visit(Factor factor) {
		if(factor.getUnary() instanceof Unary_m) {
			Code.put(Code.neg);
		}
	}
	

	
	@Override
	public void visit(FactorSub_new_array factorSub_new_array) {
		Code.put(Code.newarray);
		if(factorSub_new_array.getType().struct.equals(Tab.charType)) {
			Code.put(0);
		}
		else {
			Code.put(1);
		}
	}
	

	
	@Override
	public void visit(StatementReturn statementReturn) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	@Override
	public void visit(StatementReturnExpression statementReturnExpression) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	
	
	@Override
	public void visit(DesignatorStatement_inc designatorStatement_inc) {
		if(inForUpdate) return;
		if(designatorStatement_inc.getDesignator().obj.getKind() == Obj.Elem) {
			Code.put(Code.dup2);
		}
		Code.load(designatorStatement_inc.getDesignator().obj);
		Code.loadConst(1);
		Code.put(Code.add);
		Code.store(designatorStatement_inc.getDesignator().obj);
		
	}
	
	@Override
	public void visit(DesignatorStatement_dec designatorStatement_dec) {
		if(inForUpdate) return;
		if(designatorStatement_dec.getDesignator().obj.getKind() == Obj.Elem) {
			Code.put(Code.dup2);
		}
		Code.load(designatorStatement_dec.getDesignator().obj);
		Code.loadConst(1);
		Code.put(Code.sub);
		Code.store(designatorStatement_dec.getDesignator().obj);
		
	}
	
	@Override
	public void visit(StatementRead statementRead) {
		if(statementRead.getDesignator().obj.getType().equals(Tab.charType)) {
			Code.put(Code.bread);
		}
		else 
			Code.put(Code.read);
		Code.store(statementRead.getDesignator().obj);
	}
	
	@Override
	public void visit(DesignatorStatement_func designatorStatement_func) {
		if(inForUpdate) return;
		int offset = designatorStatement_func.getDesignator().obj.getAdr() - Code.pc;
		Code.put(Code.call);
		Code.put2(offset);
		
		if(designatorStatement_func.getDesignator().obj.getType() != Tab.noType) {
			Code.put(Code.pop);
		}
		
	}
	
	@Override
	public void visit(FactorSub_func factorSub_func) {
		int offset = factorSub_func.getDesignator().obj.getAdr() - Code.pc;
		Code.put(Code.call);
		Code.put2(offset);
		
	}
	
	
	private Stack<Integer> skipCondFact = new Stack<>();
	private Stack<Integer> skipCondition = new Stack<>();
	private Stack<Integer> skipThen = new Stack<>();
	private Stack<Integer> skipElse = new Stack<>();
	
	
	private int returnRelop(Relop relop) {
		if(relop instanceof Relop_eq)
			return Code.eq;
		else if(relop instanceof Relop_ne)
			return Code.ne;
		else if(relop instanceof Relop_ge)
			return Code.ge;
		else if(relop instanceof Relop_gt)
			return Code.gt;
		else if(relop instanceof Relop_le)
			return Code.le;
		else if(relop instanceof Relop_lt)
			return Code.lt;
		else return -1;
		
	}
	
	
	// Na steku je rezultat izraza (npr: if(x))
	// Pošto jcc u MJ zahteva poređenje dve vrednosti,
	// guramo 0 na stek da bismo proverili: expr != 0
	// Ako je expr == 0 → skačemo (false grana)
	// Ako nije 0 → padamo dalje (true grana)
	//
	// putFalseJump(Code.ne, 0)
	// znači: ako expr != 0 NIJE tačno → idi na patch adresu
	//
	// Ovde pravimo "rupa skok" koji će kasnije biti popravljen (fixup).
	// skipCondFact pamti adresu tog skoka.
	@Override
	public void visit(CondFact_expr condFact_expr) {
		Code.loadConst(0);
		Code.putFalseJump(Code.ne, 0); // nije uslov ispunjen
		skipCondFact.push(Code.pc - 2);
		// e sad ako je true ne skacem nego
		

	}
	
	
	
	// Ovo je slučaj: expr1 relop expr2
	// Oba izraza su već na steku.
	//
	// putFalseJump(relop, 0)
	// znači: ako relacija NIJE zadovoljena → skoči
	//
	// Skok je privremen (0), kasnije ga fixujemo.
	// skipCondFact pamti gde treba da se upiše prava adresa.
	@Override
	public void visit(CondFact_expr_r_expr condFact_expr_r_expr) {
		Code.putFalseJump(returnRelop(condFact_expr_r_expr.getRelop()), 0); // nije uslov ispunjen
		skipCondFact.push(Code.pc - 2);
		// e sad ako je true ne skacem nego
		

	}
	
	
	// Završili smo jedan AND lanac.
	//
	// Ako smo ovde, znači da su svi CondFact u ovom termu TRUE.
	// Zato generišemo bezuslovni skok u THEN granu.
	//
	// putJump(0)
	// Pravimo rupu koju kasnije povezujemo sa THEN delom.
	//
	// skipCondition pamti tu adresu.
	//
	// Sada fixujemo sve false-skoke iz skipCondFact,
	// jer AND lanac ne sme dalje da se evaluira kad je jedan false.
	@Override
	public void visit(CondTerm condTerm) {
		//ovdje su sve tacne znaci
		Code.putJump(0); // prosle znaci uslov idu then granu
		skipCondition.push(Code.pc - 2);
		//e sad vracam one izbacene 
		while(!skipCondFact.empty())
			Code.fixup(skipCondFact.pop());

	}
	
	
	// Završena kompletna uslovna konstrukcija (može imati OR).
	//
	// Ako NIJEDAN term nije true,
	// skačemo na ELSE.
	//
	// putJump(0) → rupa za ELSE
	//
	// skipThen pamti tu adresu.
	//
	// skipCondition sada fixujemo da idu u THEN blok.
	@Override
	public void visit(Condition condition) {
		//netacne
		Code.putJump(0); //odose na else netacne.. nema vise orova nema sanse za true
		skipThen.push(Code.pc - 2);
		//sad sam u then
		while(!skipCondition.empty())
			Code.fixup(skipCondition.pop());

		
		//sad ostaje 1 tacna
	}
	
	
	
	
	// IF bez ELSE.
	//
	// skipThen je skok koji je vodio u ELSE.
	// Pošto ELSE ne postoji,
	// fixujemo ga da ide odmah posle IF bloka.
	@Override
	public void visit(StatementElse_no statementElse_no) {
		//nema elsa 
		Code.fixup(skipThen.pop());
	}
	
	
	// IF bez ELSE.
	//
	// skipThen je skok koji je vodio u ELSE.
	// Pošto ELSE ne postoji,
	// fixujemo ga da ide odmah posle IF bloka.
	@Override
	public void visit(Else else_) {
		//tacne
		Code.putJump(0); //tacne idu na kraj else
		skipElse.push(Code.pc - 2);
		Code.fixup(skipThen.pop());
		//netacne
	}
	
	
	// Završili smo ELSE blok.
	//
	// skipElse je skok koji je dolazio iz THEN.
	// Sada ga fixujemo da ide ovde (iza ELSE).
	@Override
	public void visit(StatementElse_yes statementElse_yes) {
		//nema elsa 
		Code.fixup(skipElse.pop());
		//netacne + tacne
	}
	
	
	
	
	
	
	
	/* =========================================================
	   NIVO A
	   ========================================================= */

	/* ---------------------------------------------------------
	1) print(arr);
	-------------------------------------------------------------

	// Na steku: arr

	Code.put(Code.dup);               // arr arr
	Code.put(Code.arraylength);       // arr len
	Code.loadConst(0);                // arr len i=0

	int loopStart = Code.pc;

	// uslov i < len
	Code.put(Code.dup_x1);            // arr i len i
	Code.put(Code.pop);               // arr i len
	Code.put(Code.dup_x1);            // arr len i len
	Code.putFalseJump(Code.lt, 0);
	int exit = Code.pc - 2;

	// telo
	Code.put(Code.dup_x2);            // i arr len i
	Code.put(Code.pop);               // i arr len
	Code.put(Code.dup_x1);            // i len arr len
	Code.put(Code.pop);               // i len arr
	Code.put(Code.dup_x2);            // arr i len arr
	Code.put(Code.aload);             // arr i elem

	Code.loadConst(5);
	Code.put(Code.print);

	// i++
	Code.loadConst(1);
	Code.put(Code.add);

	Code.putJump(loopStart);
	Code.fixup(exit);

	Code.put(Code.pop);               // cleanup arr
	--------------------------------------------------------- */


	/* ---------------------------------------------------------
	1b) print(arr, N);
	-------------------------------------------------------------

	// Na steku: arr
	Code.loadConst(N);
	Code.put(Code.aload);
	Code.loadConst(5);
	Code.put(Code.print);

	--------------------------------------------------------- */


	/* ---------------------------------------------------------
	2) a = #arr;  // MAX NIZA
	-------------------------------------------------------------

	// arr
	Code.put(Code.dup);               // arr arr
	Code.put(Code.arraylength);       // arr len
	Code.loadConst(1);
	Code.put(Code.sub);               // arr i=len-1

	Code.put(Code.dup_x1);            // i arr i
	Code.put(Code.aload);             // i max

	Code.loadConst(1);
	Code.put(Code.sub);               // i--

	int whileStart = Code.pc;

	// while(i >= 0)
	Code.put(Code.dup);
	Code.loadConst(0);
	Code.putFalseJump(Code.ge, 0);
	int exit = Code.pc - 2;

	// if(arr[i] > max)
	Code.put(Code.dup_x1);
	Code.put(Code.dup_x1);
	Code.put(Code.aload);
	Code.putFalseJump(Code.le, 0);
	int skip = Code.pc - 2;

	Code.put(Code.pop);
	Code.put(Code.aload);             // max = arr[i]

	Code.fixup(skip);

	// i--
	Code.loadConst(1);
	Code.put(Code.sub);

	Code.putJump(whileStart);
	Code.fixup(exit);

	Code.put(Code.pop);               // cleanup arr
	--------------------------------------------------------- */


	/* ---------------------------------------------------------
	3) final niz
	-------------------------------------------------------------

	// Kod newarray:
	Code.put(Code.newarray);
	Code.put(1);

	// Napravi pomocni bool niz iste duzine

	// Kod dodele arr[i]=x:

	Code.put(Code.dup2);              // arr i arr i
	// load flags array
	// aload flags[i]
	// ako !=0 → trap
	Code.put(Code.trap);
	Code.put(1);

	// posle store:
	Code.loadConst(1);
	Code.put(Code.astore);            // flags[i]=1
	--------------------------------------------------------- */


	/* ---------------------------------------------------------
	4) arr ^ 4;   // množi svaki element
	-------------------------------------------------------------

	// arr
	Code.put(Code.dup);
	Code.put(Code.arraylength);
	Code.loadConst(0);

	int loop = Code.pc;

	// i < len
	Code.put(Code.dup_x1);
	Code.putFalseJump(Code.lt, 0);
	int exit2 = Code.pc - 2;

	// arr[i] *= 4
	Code.put(Code.dup_x2);
	Code.put(Code.dup_x2);
	Code.put(Code.aload);
	Code.loadConst(4);
	Code.put(Code.mul);
	Code.put(Code.astore);

	// i++
	Code.loadConst(1);
	Code.put(Code.add);

	Code.putJump(loop);
	Code.fixup(exit2);

	Code.put(Code.pop);
	--------------------------------------------------------- */


	/* ---------------------------------------------------------
	5) arr1 = arr2 @ arr3;
	(laksa varijanta - iste duzine)
	-------------------------------------------------------------

	// arr2 arr3
	Code.put(Code.dup2);
	Code.put(Code.arraylength);
	Code.put(Code.dup_x1);
	Code.put(Code.arraylength);
	Code.putFalseJump(Code.eq, 0);
	Code.put(Code.trap);
	Code.put(1);

	// newarray(len)
	Code.put(Code.newarray);
	Code.put(1);

	Code.loadConst(0);
	int loop3 = Code.pc;

	// i < len
	Code.putFalseJump(Code.lt, 0);
	int exit3 = Code.pc - 2;

	// new[i] = arr2[i] + arr3[i]
	Code.put(Code.aload);
	Code.put(Code.aload);
	Code.put(Code.add);
	Code.put(Code.astore);

	Code.loadConst(1);
	Code.put(Code.add);

	Code.putJump(loop3);
	Code.fixup(exit3);
	--------------------------------------------------------- */


	/* =========================================================
	   NIVO B
	   ========================================================= */

	/* ---------------------------------------------------------
	WHILE
	-------------------------------------------------------------

	int start = Code.pc;

	// condition
	Code.putFalseJump(Code.eq, 0);
	int exitW = Code.pc - 2;

	// body

	Code.putJump(start);
	Code.fixup(exitW);
	--------------------------------------------------------- */


	/* ---------------------------------------------------------
	FOREACH (i : arr)
	-------------------------------------------------------------

	// arr
	Code.put(Code.dup);
	Code.put(Code.arraylength);
	Code.loadConst(0);

	int loopF = Code.pc;

	// i < len
	Code.putFalseJump(Code.lt, 0);
	int exitF = Code.pc - 2;

	// load arr[i]
	Code.put(Code.dup_x2);
	Code.put(Code.aload);
	// store u i

	Code.loadConst(1);
	Code.put(Code.add);

	Code.putJump(loopF);
	Code.fixup(exitF);
	Code.put(Code.pop);
	--------------------------------------------------------- */


	/* ---------------------------------------------------------
	FOR
	-------------------------------------------------------------

	// INIT

	int condStart = Code.pc;

	// CONDITION
	Code.putFalseJump(Code.eq, 0);
	int exitFor = Code.pc - 2;

	// BODY

	// UPDATE

	Code.putJump(condStart);
	Code.fixup(exitFor);
	--------------------------------------------------------- */


	/* ---------------------------------------------------------
	TERNARNI
	-------------------------------------------------------------

	// condition
	Code.putFalseJump(Code.eq, 0);
	int falseJ = Code.pc - 2;

	// TRUE expr
	Code.putJump(0);
	int endT = Code.pc - 2;

	Code.fixup(falseJ);

	// FALSE expr

	Code.fixup(endT);
	--------------------------------------------------------- */


	/* ---------------------------------------------------------
	expr1 <=> expr2
	-------------------------------------------------------------

	Code.put(Code.dup2);
	Code.putFalseJump(Code.gt, 0);
	Code.loadConst(1);
	Code.putJump(end);

	Code.loadConst(-1);
	Code.putJump(end);

	Code.loadConst(0);
	--------------------------------------------------------- */


	/* ---------------------------------------------------------
	a##  (parno kvadrat, neparno kub)
	-------------------------------------------------------------

	Code.put(Code.dup);
	Code.loadConst(2);
	Code.put(Code.rem);
	Code.putFalseJump(Code.eq, 0);

	Code.put(Code.dup);
	Code.put(Code.mul);       // kvadrat

	Code.putJump(end);

	Code.put(Code.dup);
	Code.put(Code.dup);
	Code.put(Code.mul);
	Code.put(Code.mul);       // kub
	--------------------------------------------------------- */


	/* ---------------------------------------------------------
	GOTO / LABEL
	-------------------------------------------------------------

	// LABEL:
	hmLabel.put(name, Code.pc);

	// GOTO:
	Code.putJump(0);
	hmGoto.add(Code.pc - 2);

	// kasnije fixup svih zapamcenih
	--------------------------------------------------------- */

	



	private Stack<Integer> forCondStart = new Stack<>();
	private Stack<Integer> forUpdateStart = new Stack<>();
	private Stack<Integer> forFalseJump = new Stack<>();
	private Stack<List<Integer>> forBreak = new Stack<>();
	private Stack<List<Integer>> forContinue = new Stack<>();

	private boolean inForUpdate = false;
	
	
	
	
	
	@Override
	public void visit(ForStart node) {
	    forBreak.push(new ArrayList<>());
	    forContinue.push(new ArrayList<>());
	}


	
	// Ovde počinje deo uslova.
	//
	// Pamti se adresa početka uslova.
	// Na ovu adresu ćemo se vraćati posle UPDATE dela.
	@Override
	public void visit(ForInit_stmt node) {
	    forCondStart.push(Code.pc);
	}

	@Override
	public void visit(ForInit_empty node) {
	    forCondStart.push(Code.pc);
	}


	
	// Condition sistem je već generisao skipThen (false skok).
	//
	// Taj skok znači: izađi iz petlje.
	//
	// Prebacujemo ga u forFalseJump stack
	// da ga kasnije fixujemo na kraj for petlje.
	@Override
	public void visit(ForCond_cond node) {

	    // condition sistem već generiše skipThen adresu
	    if (!skipThen.empty()) {
	        forFalseJump.push(skipThen.pop());
	    }
	}


	// Završio se uslov.
	//
	// Sledeći deo je UPDATE.
	//
	// update deo NE SME da se izvrši odmah.
	// Zato podižemo flag inForUpdate = true
	// i pamtimo gde UPDATE počinje.
	@Override
	public void visit(CondEnd node) {

	    // UPDATE deo sledi — preskoči ga sad
	    inForUpdate = true;

	    // zapamti gde update počinje
	    forUpdateStart.push(Code.pc);
	}

	@Override
	public void visit(ForUpdate_empty node) {
	    // Nema update koda - samo resetuj flag
	    inForUpdate = false;
	}
	
	
	// Završava se cela for petlja.
	//
	// 1. Fixujemo continue skokove → oni skaču na UPDATE.
	// 2. Generišemo UPDATE kod.
	// 3. Generišemo skok nazad na uslov (condStart).
	// 4. Fixujemo falseJump → izlaz iz petlje.
	// 5. Fixujemo break skokove → svi skaču ovde (kraj petlje).
	//
	// Ovo kompletira ciklus:
	//
	// INIT
	// → CONDITION
	// → BODY
	// → UPDATE
	// → CONDITION
	@Override
	public void visit(StatementFor node) {
	    inForUpdate = false;

	    int condStart = forCondStart.pop();
	    
	    // Ako nema update-a, forUpdateStart može biti prazan
	    int updateStart = !forUpdateStart.isEmpty() ? forUpdateStart.pop() : -1;

	    List<Integer> continueList = forContinue.pop();
	    List<Integer> breakList = forBreak.pop();

	    // continue skače na UPDATE (ili nazad na uslov ako nema update-a)
	    for (int adr : continueList) {
	        Code.fixup(adr);
	    }

	    // Generiši update SAMO ako postoji
	    if (node.getForUpdate() instanceof ForUpdate_stmt) {
	        inForUpdate = false; // osiguraj da se update izvršava
	        node.getForUpdate().traverseBottomUp(this);
	    }

	    // Skok nazad na uslov
	    Code.putJump(condStart);

	    // Fixup false jump (izlaz iz petlje kad uslov nije ispunjen)
	    if (!forFalseJump.empty()) {
	        Code.fixup(forFalseJump.pop());
	    }

	    for (int adr : breakList) {
	        Code.fixup(adr);
	    }
	}



	
	



	

	
	private Stack<List<Integer>> breakJump = new Stack<>();
	private Stack<List<Integer>> continueJump = new Stack<>();
	
	
	private Stack<Integer> switchStartAddrs = new Stack<>();
    private Map<Integer, LinkedList<Integer>> breaksInSwitches = new HashMap<>();
    private Stack<Boolean> insideSwitch = new Stack<>();
    
    
    @Override
    public void visit(SwitchStart switchStart) {
        switchStartAddrs.push(Code.pc);
        breaksInSwitches.put(Code.pc, new LinkedList<>());
        insideSwitch.push(true);
    }

	
    @Override
    public void visit(StatementBreak breakStatement) {

        Code.putJump(0);
        int breakAddr = Code.pc - 2;

        // ako smo unutar switch
        if (!insideSwitch.isEmpty() && insideSwitch.peek()) {

            breaksInSwitches
                .get(switchStartAddrs.peek())
                .add(breakAddr);

        }
        // inače for
        else if (!forBreak.isEmpty()) {

            forBreak.peek().add(breakAddr);

        }
        else {
            System.err.println("break van for/switch!");
        }
    }


	


 // Continue skače na UPDATE deo petlje.
    //
    // Ako smo u switch-u unutar for-a,
    // moramo skinuti switch expression sa steka
    // da bismo izbegli stack leak.
    //
    // putJump(0) → rupa za UPDATE adresu.
    //
    // forContinue lista pamti gde da se upiše prava adresa.
	@Override
	public void visit(StatementContinue node) {
		if (!insideSwitch.isEmpty() && insideSwitch.peek()) {
	        Code.put(Code.pop); // skini switch expression
	    }
	    Code.putJump(0);
	    forContinue.peek().add(Code.pc - 2);
	}
	

	
	
	// Struktura jednog case:
	//
	// jmp X        ← preskoči prethodni case blok
	// dup          ← kopiraj switch expression
	// const n      ← vrednost case-a
	// jcc ne       ← ako nije jednako → idi na sledeći case
	//
	// Ovde se NE skida originalni expression.
	// On se skida tek na kraju switch-a.
	//
	// put2(jmpAddr + 1, ...)
	// patchuje prvi jmp da preskače test kad je prethodni case izvršen.
	@Override
	public void visit(CaseLabel caseLabel) {

	    int jmpAddr = Code.pc;
	    Code.putJump(0);

	    caseLabel.obj = new Obj(Code.pc, "", null);

	    Code.put(Code.dup);
	    Code.loadConst(caseLabel.getN1());

	    caseLabel.obj.setAdr(Code.pc);

	    Code.put(Code.jcc + Code.ne);
	    Code.put2(0);

	    

	    Code.put2(jmpAddr + 1, Code.pc - jmpAddr);
	}


	@Override
	public void visit(StatementSwitch switchStatement) {

	    int startOfSwitchAddr = switchStartAddrs.pop();
	    int endOfSwitchAddr = Code.pc;

	    CaseList currentCase = switchStatement.getCaseList();
	    int prevCaseStartAddr = 0;

	    if (currentCase instanceof Case) {

	        int caseJmpAddr = ((Case)currentCase).getCaseLabel().obj.getAdr();
	        prevCaseStartAddr = ((Case)currentCase).getCaseLabel().obj.getKind();

	        Code.put2(caseJmpAddr + 1, endOfSwitchAddr - caseJmpAddr);

	        if (((Case)currentCase).getCaseList() instanceof NoCase) {
	            Code.put2(prevCaseStartAddr - 2, 3);
	        }

	        currentCase = ((Case)currentCase).getCaseList();
	    }
	    else {
	        Code.put(Code.pop);
	    }

	    while (currentCase instanceof Case) {

	        int caseJmpAddr = ((Case)currentCase).getCaseLabel().obj.getAdr();

	        Code.put2(caseJmpAddr + 1, prevCaseStartAddr - caseJmpAddr);

	        prevCaseStartAddr = ((Case)currentCase).getCaseLabel().obj.getKind();

	        if (((Case)currentCase).getCaseList() instanceof NoCase) {
	            Code.put2(prevCaseStartAddr - 2, 3);
	        }

	        currentCase = ((Case)currentCase).getCaseList();
	    }

	    for (int breakAddr : breaksInSwitches.get(startOfSwitchAddr)) {
	        Code.fixup(breakAddr);
	    }
	    Code.put(Code.pop);
	    breaksInSwitches.remove(startOfSwitchAddr);
	    insideSwitch.pop();
	}

	


	
	



	
	private Stack<Integer> ternaryFalse = new Stack<>();
	private Stack<Integer> ternaryEnd = new Stack<>();

	
	
	// Završili smo TRUE deo.
	//
	// skipThen je skok koji vodi u FALSE deo.
	//
	// Generišemo:
	// putJump(0) → skok na kraj ternarnog izraza
	//
	// ternaryEnd pamti tu adresu.
	//
	// Zatim fixujemo falseJump
	// da FALSE deo počne ovde.
	@Override
	public void visit(TernaryMid node) {

	    int falseJump = skipThen.pop();

	    Code.putJump(0);
	    ternaryEnd.push(Code.pc - 2);

	    Code.fixup(falseJump);
	}


	
	// Završio se FALSE deo.
	//
	// Fixujemo skok iz TRUE dela
	// da ide iza ternarnog izraza.
	//
	// Na steku mora ostati TAČNO jedna vrednost.
	@Override
	public void visit(ExprTernary node) {
	    Code.fixup(ternaryEnd.pop());
	}




	



	


	
	
}
