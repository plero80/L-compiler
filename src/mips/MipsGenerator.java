/***********/
/* PACKAGE */
/***********/
package mips;

/*******************/
/* GENERAL IMPORTS */
/*******************/
import java.io.PrintWriter;

/*******************/
/* PROJECT IMPORTS */
/*******************/
import temp.*;
import ir.*;

public class MipsGenerator
{
	private final MipsGloballabels mgl = MipsGloballabels.getInstance();

	private static final int WORD_SIZE=4;
	/***********************/
	/* The file writer ... */
	/***********************/
	private PrintWriter fileWriter;


	// global variables for runtime jumps

	

	/***********************/
	/* The file writer ... */
	/***********************/
	public void finalizeFile()
	{
		fileWriter.print("\tli $v0,10\n");
		fileWriter.print("\tsyscall\n");
		fileWriter.close();
	}


	// library functions and syscalls
	public void printInt(Temp t)
	{
		int idx=t.getSerialNumber();
		// fileWriter.format("\taddi $a0,$t%d,0\n",idx);
		fileWriter.format("\tmove $a0,$t%d\n",idx);
		fileWriter.format("\tli $v0,1\n");
		fileWriter.format("\tsyscall\n");
		fileWriter.format("\tli $a0,32\n");
		fileWriter.format("\tli $v0,11\n");
		fileWriter.format("\tsyscall\n");
	}


	// PrintString
	public void printString(Temp t){
		fileWriter.format("\tmove $a0, $t%d\n",t.getSerialNumber());
		fileWriter.format("\tli $v0, 4\n");
		fileWriter.format("\tsyscall\n");
	}

	
	public void print_error(String addr){
		fileWriter.format("\tli $v0, 4\n");
		fileWriter.format("\tla $a0, %s\n",addr);
		fileWriter.format("\tsyscall\n");
	}


	public void exit(){
		fileWriter.format("\tli $v0, 10\n");
		fileWriter.format("\tsyscall\n");
	}


	// help functions :
	// call runtime function
	public void call_runtime(int dst, String name){

		fileWriter.format("\tsubu $sp, $sp, 4\n");
		fileWriter.format("\tsw $ra, 0($sp)\n");
		fileWriter.format("\tjal %s\n",mgl.getLabel(name));
		fileWriter.format("\tlw $ra, 0($sp)\n");
		fileWriter.format("\taddiu $sp, $sp, 4\n");
		fileWriter.format("\tmove $t%d, $v0\n", dst);
	}


	public void call_runtime(String dst, String name){

		if(dst == null){
			fileWriter.format("\tsubu $sp, $sp, 4\n");
			fileWriter.format("\tsw $ra, 0($sp)\n");
			fileWriter.format("\tjal %s\n",mgl.getLabel(name));
			fileWriter.format("\tlw $ra, 0($sp)\n");
			fileWriter.format("\taddiu $sp, $sp, 4\n");
			// Without getting return value
		}
		else{
			fileWriter.format("\tsubu $sp, $sp, 4\n");
			fileWriter.format("\tsw $ra, 0($sp)\n");
			fileWriter.format("\tjal %s\n",mgl.getLabel(name));
			fileWriter.format("\tlw $ra, 0($sp)\n");
			fileWriter.format("\taddiu $sp, $sp, 4\n");
			fileWriter.format("\tmove %s, $v0\n", dst);
		}

		
	}


	// Runtime functions checkers : 

	// divition with zero 
	public void division_with_zero_function(){
		String label = mgl.getLabel("div_zero");
		String check_div_ok = label + "div_ok";
		String check_div_error = label + "div_error";

		fileWriter.format("\t%s:\n",label);

		// Check division with zero:
		fileWriter.format("\tbeqz $s0, %s\n",check_div_error);
		fileWriter.format("\tj %s\n",check_div_ok);

		fileWriter.format("\t%s:\n",check_div_error);
		print_error("string_illegal_div_by_0");
		exit();
		
		fileWriter.format("\t%s:\n",check_div_ok);
		jr();
	}

	public void division_with_zero_check(int dst){
		// fill jump to the code. 
		fileWriter.format("\tmove $s0, $t%d\n",dst);
		call_runtime(null,"div_zero");
	}


	// Bound for integers	
	public void bound_check_function(){
		String label = mgl.getLabel("bound"); 
		String first_bound = label + "_first";
		String second_bound = label + "_second";

		fileWriter.format("\n\t%s:\n",label);

		fileWriter.format("\tble $s0, %d, %s\n",32767,first_bound);
		fileWriter.format("\tli $s0, %d\n", 32767);
		fileWriter.format("\t%s:\n",first_bound);

		fileWriter.format("\tbge $s0, %d, %s\n",-32768,second_bound);
		fileWriter.format("\tli $s0, %d\n", -32768);
		fileWriter.format("\t%s:\n",second_bound);

		fileWriter.format("\tmove $v0, $s0\n");
		jr(); // return back to the code
	}

	// function that checks boundries
	public void bound_check(int dst){
		// fill jump to the code. 
		fileWriter.format("\n\tmove $s0, $t%d\n",dst);
		call_runtime(dst,"bound");
	}



	// String runtime equal condition
	public void string_equal_function(){
		String label = mgl.getLabel("str_eq");
		String loop = mgl.getLabel("str_eq_loop");
		String neq = mgl.getLabel("str_neq_label");
		String end = mgl.getLabel("str_eq_end");

		String nil_label = label + "_" + "nil";
		String nil_end = label + "_" + "nil_end";
		String reg_label = label + "_" + "regular";
	
		fileWriter.format("\n\t%s:\n",label);
		// Check if one of them is nil.
		fileWriter.format("\tbeq $s0, $zero, %s\n",nil_label);
		fileWriter.format("\tbeq $s1, $zero, %s\n",nil_label);
		fileWriter.format("\tj %s\n",reg_label);

		fileWriter.format("\n\t%s:\n",nil_label);
		fileWriter.format("\tli $s4, 1\n");
		fileWriter.format("\tbeq $s0, $s1, %s\n",nil_end);
		fileWriter.format("\tli $s4, 0\n");
		fileWriter.format("\n\t%s:\n",nil_end);
		fileWriter.format("\tmove $v0, $s4\n");
		jr();

		// checking equality for each byte.
		fileWriter.format("\n\t%s:\n",reg_label);
		fileWriter.format("\tli $s4, 1\n");
		fileWriter.format("\t%s:\n",loop);
		fileWriter.format("\tlb $s2, 0($s0)\n");
		fileWriter.format("\tlb $s3, 0($s1)\n");
		fileWriter.format("\tbne $s2, $s3, %s\n",neq);
		fileWriter.format("\tbeq $s2, $zero, %s\n",end);
		fileWriter.format("\taddiu $s0, $s0, 1\n");
		fileWriter.format("\taddiu $s1, $s1, 1\n");
		fileWriter.format("\tj %s\n",loop);
		fileWriter.format("\t%s:\n",neq);
		fileWriter.format("\tli $s4, 0\n");
		fileWriter.format("\t%s:\n",end);

		fileWriter.format("\tmove $v0, $s4\n");
		jr();
	}

	// The codegen for s1=s2
	public void string_equal(Temp dst, Temp oprnd1, Temp oprnd2){
		int i1 =oprnd1.getSerialNumber();
		int i2 =oprnd2.getSerialNumber();
		int dstidx=dst.getSerialNumber();
		fileWriter.format("\tmove $s0, $t%d\n",i1);
		fileWriter.format("\tmove $s1, $t%d\n",i2);
		fileWriter.format("\tsubu $sp, $sp, 4\n");
		fileWriter.format("\tsw $ra, 0($sp)\n");
		fileWriter.format("\tjal %s\n",mgl.getLabel("str_eq"));
		fileWriter.format("\tlw $ra, 0($sp)\n");
		fileWriter.format("\taddiu $sp, $sp, 4\n");
		fileWriter.format("\tmove $t%d, $v0\n", dstidx);
	}

	// Checking the length for s1+s2
	public void string_length(){
		// Assume $s0 holding the address for the string
		// $s2 is the counter we return

		String label = mgl.getLabel("str_length");
		String loop = mgl.getLabel("str_length_loop");
		String end = mgl.getLabel("str_length_end");

		fileWriter.format("\n\t%s:\n",label);
		fileWriter.format("\tli $s2, 0\n");
		fileWriter.format("\t%s:\n",loop);
		fileWriter.format("\tlb $s1, 0($s0)\n");
		fileWriter.format("\tbeq $s1, $zero, %s\n",end);
		fileWriter.format("\taddiu $s2, $s2, 1\n");
		fileWriter.format("\taddiu $s0, $s0, 1\n");
		fileWriter.format("\tj %s\n",loop);
		fileWriter.format("\t%s:\n",end);
		fileWriter.format("\tmove $v0, $s2\n");

		jr();
	}


	// Constructing s1 + s2 and returning the address.
	public void string_add_function(){
		// Assume:
		// $s4 = len(str1), $s5 = len(str2)
		// $s0 = str1 address, $s1 = str2 address

		String label = mgl.getLabel("str_add");
		String loop = mgl.getLabel("str_add_loop");
		String loop_first = loop + "_1";
		String loop_second = loop + "_2";
		String end = mgl.getLabel("str_add_end");
		String end_first = end + "_1";
		String end_second = end + "_2";

		fileWriter.format("\n\t%s:\n", label);

		// a0 = len1 + len2 + 1   (bytes to allocate)
		fileWriter.format("\taddu $a0, $s4, $s5\n");
		fileWriter.format("\taddiu $a0, $a0, 1\n");

		// syscall 9 -> v0 = allocated pointer
		fileWriter.format("\tli $v0, 9\n");
		fileWriter.format("\tsyscall\n");

		// s3 = write cursor, v0 stays as base pointer (return value)
		fileWriter.format("\tmove $s3, $v0\n");

		// Copy first string
		fileWriter.format("\tli $s2, 0\n");
		fileWriter.format("\t%s:\n", loop_first);
		fileWriter.format("\tbge $s2, $s4, %s\n", end_first);
		fileWriter.format("\tlb $s6, 0($s0)\n");
		fileWriter.format("\tsb $s6, 0($s3)\n");
		fileWriter.format("\taddiu $s2, $s2, 1\n");
		fileWriter.format("\taddiu $s0, $s0, 1\n");
		fileWriter.format("\taddiu $s3, $s3, 1\n");
		fileWriter.format("\tj %s\n", loop_first);
		fileWriter.format("\t%s:\n", end_first);

		// Copy second string
		fileWriter.format("\tli $s2, 0\n");
		fileWriter.format("\t%s:\n", loop_second);
		fileWriter.format("\tbge $s2, $s5, %s\n", end_second);
		fileWriter.format("\tlb $s6, 0($s1)\n");
		fileWriter.format("\tsb $s6, 0($s3)\n");
		fileWriter.format("\taddiu $s2, $s2, 1\n");
		fileWriter.format("\taddiu $s1, $s1, 1\n");
		fileWriter.format("\taddiu $s3, $s3, 1\n");
		fileWriter.format("\tj %s\n", loop_second);
		fileWriter.format("\t%s:\n", end_second);

		// Null terminator
		fileWriter.format("\tsb $zero, 0($s3)\n");

		// v0 already holds base pointer (the return value)
		jr();
	}


	// Nil Check
	public void nil_check_function(){
		// Assume that $s0 holds the value
		String label = mgl.getLabel("nil_eq");
		String end = label + "_end";

		fileWriter.format("\t%s:\n",label);
		fileWriter.format("\tbeq $s0, $zero, %s\n",end);

		jr();

		fileWriter.format("\t%s:\n",end);
		print_error("string_invalid_ptr_dref");
		exit();

	}


	public void nil_check(int dst){
		fileWriter.format("\n\tmove $s0, $t%d\n",dst);
		call_runtime(null,"nil_eq");
	}


	// Array access check
	public void array_access_check_function(){
		// expects: $s1 = length, $s2 = index
		String label = mgl.getLabel("array_access_check");
		String err = label + "_err";

		fileWriter.format("\t%s:\n", label);

		// idx < 0  -> error
		fileWriter.format("\tbltz $s2, %s\n", err);

		// idx >= len -> error
		fileWriter.format("\tbge $s2, $s1, %s\n", err);

		fileWriter.format("\tjr $ra\n");

		fileWriter.format("\t%s:\n", err);
		print_error("string_access_violation");
		exit();
	}


	// Check if allocating array is correct
	public void array_allocate_check(){
		//$s2 = index
		String label = mgl.getLabel("array_allocate_check");
		String err = label + "_err";

		fileWriter.format("\t%s:\n", label);

		// idx < 0  -> error
		fileWriter.format("\tbltz $s2, %s\n", err);


		fileWriter.format("\tjr $ra\n");

		fileWriter.format("\t%s:\n", err);
		print_error("string_access_violation");
		exit();
	}


	// Write data in global memory
	public void allocate(String varName)
	{		
		fileWriter.format("\t%s: .word 721\n",varName);
	}

	public void allocate(String varName,int value)
	{
		fileWriter.format("\t%s: .word %d\n",varName,value);
	}
	public void allocate_no_label(String valName)
	{
		fileWriter.format("\t.word %s\n",valName);
	}
	public void allocate(String varName,String str)
	{
		fileWriter.format("\t%s: .asciiz \"%s\" \n",varName,str);
	}

	public void output_text()
	{
		fileWriter.format("\n.text\n");
	}

	public void label(String inlabel)
	{
		fileWriter.format("%s:\n",inlabel);
	}	

	// Prologue and epilogue

	public void prologue(int size)
	{
		fileWriter.format("# prologue\n");

		
		fileWriter.format("\tsubu $sp, $sp, 4\r\n" + 
							"\tsw $ra, 0($sp)\r\n" + 
							"\tsubu $sp, $sp, 4\r\n" + 
							"\tsw $fp, 0($sp)\r\n" + 
							"\tmove $fp, $sp\r\n" + 
							"\tsubu $sp, $sp, 4\r\n" + 
							"\tsw $t0, 0($sp)\r\n" + 
							"\tsubu $sp, $sp, 4\r\n" + 
							"\tsw $t1, 0($sp)\r\n" + 
							"\tsubu $sp, $sp, 4\r\n" + 
							"\tsw $t2, 0($sp)\r\n" + 
							"\tsubu $sp, $sp, 4\r\n" + 
							"\tsw $t3, 0($sp)\r\n" + 
							"\tsubu $sp, $sp, 4\r\n" + 
							"\tsw $t4, 0($sp)\r\n" + 
							"\tsubu $sp, $sp, 4\r\n" + 
							"\tsw $t5, 0($sp)\r\n" + 
							"\tsubu $sp, $sp, 4\r\n" + 
							"\tsw $t6, 0($sp)\r\n" + 
							"\tsubu $sp, $sp, 4\r\n" + 
							"\tsw $t7, 0($sp)\r\n" + 
							"\tsubu $sp, $sp, 4\r\n" + 
							"\tsw $t8, 0($sp)\r\n" + 
							"\tsubu $sp, $sp, 4\r\n" + 
							"\tsw $t9, 0($sp)\n");
		fileWriter.format("\tsubu $sp, $sp, %d\n", size);
		fileWriter.format("\tli $v0, 0\n");
	}

	public void epilogue()
	{

		fileWriter.format("\tmove $sp, $fp\r\n" + 
						"\tlw $t0, -4($sp)\r\n" + 
						"\tlw $t1, -8($sp)\r\n" + 
						"\tlw $t2, -12($sp)\r\n" + 
						"\tlw $t3, -16($sp)\r\n" + 
						"\tlw $t4, -20($sp)\r\n" + 
						"\tlw $t5, -24($sp)\r\n" + 
						"\tlw $t6, -28($sp)\r\n" + 
						"\tlw $t7, -32($sp)\r\n" + 
						"\tlw $t8, -36($sp)\r\n" + 
						"\tlw $t9, -40($sp)\r\n" + 
						"\tlw $fp, 0($sp)\r\n" + 
						"\tlw $ra, 4($sp)\n");
		fileWriter.format("\taddiu $sp, $sp, 8\n");
		fileWriter.format("\tjr $ra\n");
	}	


	// new class allocation
	public void new_object(Temp temp,int size, String className){
		int dst = temp.getSerialNumber();

		size += 1; // We need memory to save pointer for v_table

		// Allocating memory for the object
		fileWriter.format("\tli $s0, %d\n",4*size);
		fileWriter.format("\tli $v0, 9\n");
		fileWriter.format("\tmove $a0, $s0\n");
		fileWriter.format("\tsyscall\n");
		fileWriter.format("\tmove $t%d, $v0\n",dst);


		fileWriter.format("\tla $s0, vt_%s\n",className);
		fileWriter.format("\tsw $s0, 0($t%d)\n",dst);


	}

	// getting method
	public void jump_to_method(Temp obj,int offset){
		// Accessing this will be insdie $s8.
		//fileWriter.format("\tmove $s8, $t%d\n",obj.getSerialNumber());
		fileWriter.format("\tlw $s1, 0($t%d)\n",obj.getSerialNumber());
		fileWriter.format("\tlw $s2, %d($s1)\n",offset);
		fileWriter.format("\tjalr $s2\n");
	}



	// New array allocation
	public void new_array(Temp temp, Temp len){
		int dst = temp.getSerialNumber();
		int ilen = len.getSerialNumber();

		fileWriter.format("\tmove $s2, $t%d\n", ilen);
		call_runtime(null, "array_allocate_check");

		// total bytes = (len + 1) * 4
		fileWriter.format("\tmove $s0, $t%d\n", ilen);
		fileWriter.format("\taddiu $s0, $s0, 1\n");
		fileWriter.format("\tsll $s0, $s0, 2\n");

		// save length before sbrk overwrites dst register (dst may equal ilen)
		fileWriter.format("\tmove $s1, $t%d\n", ilen);

		// syscall sbrk
		fileWriter.format("\tli $v0, 9\n");
		fileWriter.format("\tmove $a0, $s0\n");
		fileWriter.format("\tsyscall\n");
		fileWriter.format("\tmove $t%d, $v0\n", dst);

		// store logical length at offset 0
		fileWriter.format("\tsw $s1, 0($t%d)\n", dst);
	}

	// Array access
	public void array_access(Temp dst, Temp ptr, Temp t_idx){

		int i_dst = dst.getSerialNumber();
		int i_ptr = ptr.getSerialNumber();
		int idx = t_idx.getSerialNumber();


		fileWriter.format("\tmove $s0, $t%d\n",i_ptr);
		call_runtime(null, "nil_eq");

		fileWriter.format("\tlw $s1, 0($t%d)\n",i_ptr);
		fileWriter.format("\tmove $s2, $t%d\n",idx);
		call_runtime(null, "array_access_check");

		fileWriter.format("\taddiu $s2, $s2, 1\n");
		fileWriter.format("\tsll $s2, $s2, 2\n");
		fileWriter.format("\taddu $s3, $s2, $t%d\n",i_ptr);
		fileWriter.format("\tlw $t%d, 0($s3)\n",i_dst);
		
	}

	// Getting the right offset for array
	public void get_array_offset(Temp dst,Temp ptr, Temp t_idx){
		
		int i_dst = dst.getSerialNumber();
		int i_ptr = ptr.getSerialNumber();
		int idx = t_idx.getSerialNumber();


		fileWriter.format("\tmove $s0, $t%d\n",i_ptr);
		call_runtime(null, "nil_eq");

		fileWriter.format("\tlw $s1, 0($t%d)\n",i_ptr);
		fileWriter.format("\tmove $s2, $t%d\n",idx);
		call_runtime(null, "array_access_check");

		fileWriter.format("\taddiu $s2, $s2, 1\n");
		fileWriter.format("\tsll $s2, $s2, 2\n");
		fileWriter.format("\taddu $s3, $s2, $t%d\n",i_ptr);
		fileWriter.format("\tmove $t%d, $s3\n",i_dst);
	}


	


	


	// sp addi and fp addi
	public void sp_addi(int size){
		fileWriter.format("\taddiu $sp, $sp, %d\n",size);
	}


	public void store_stack(Temp t){
		fileWriter.format("\tsubu $sp, $sp, 4\n");
		fileWriter.format("\tsw $t%d, 0($sp)\n",t.getSerialNumber());
	}


	// Load and save commands
	public void load(Temp dst, String varName)
	{
		int idxdst=dst.getSerialNumber();
		fileWriter.format("\tlw $t%d, %s\n",idxdst,varName);
	}
	public void loadsr(String sreg, String varName)
	{
		fileWriter.format("\tlw %s, %s\n",sreg,varName);
	}
	public void store(String varName, Temp src)
	{
		int idxsrc=src.getSerialNumber();
		fileWriter.format("\tsw $t%d, %s\n",idxsrc,varName);
	}


	// Save in register commands
	public void li(Temp t, int value)
	{
		int idx=t.getSerialNumber();
		fileWriter.format("\tli $t%d, %d\n",idx,value);
	}


	// Load address
	public void la(Temp t, String label)
	{
		int idx=t.getSerialNumber();
		fileWriter.format("\tla $t%d, %s\n",idx,label);
	}


	// Basic operations
	public void add(Temp dst, Temp oprnd1, Temp oprnd2)
	{
		int i1 =oprnd1.getSerialNumber();
		int i2 =oprnd2.getSerialNumber();
		int dstidx=dst.getSerialNumber();

		fileWriter.format("\taddu $t%d, $t%d, $t%d\n",dstidx,i1,i2);

		// Bounded checks: 
		//bound_check(dstidx);
		
	}
	public void sub(Temp dst, Temp oprnd1, Temp oprnd2)
	{
		int i1 =oprnd1.getSerialNumber();
		int i2 =oprnd2.getSerialNumber();
		int dstidx=dst.getSerialNumber();

		fileWriter.format("\tsubu $t%d, $t%d, $t%d\n",dstidx,i1,i2);

		// Bounded checks: 
		//bound_check(dstidx);
		
	}

	public void div(Temp dst, Temp oprnd1, Temp oprnd2)
	{
		int i1 =oprnd1.getSerialNumber();
		int i2 =oprnd2.getSerialNumber();
		int dstidx=dst.getSerialNumber();

		// Check division with zero:
		division_with_zero_check(i2);

		// MIPS div truncates toward zero, which matches the language spec
		fileWriter.format("\tdiv $t%d, $t%d\n",i1,i2);
		fileWriter.format("\tmflo $t%d\n",dstidx);
	}

	public void mul(Temp dst, Temp oprnd1, Temp oprnd2)
	{
		int i1 =oprnd1.getSerialNumber();
		int i2 =oprnd2.getSerialNumber();
		int dstidx=dst.getSerialNumber();

		fileWriter.format("\tmult $t%d, $t%d\n", i1, i2);
    	fileWriter.format("\tmflo $t%d\n", dstidx);

		// Bounded checks: 
		//bound_check(dstidx);
	}

	
	
	// Return
	public void return_val(Temp t)
	{
		fileWriter.format("\tmove $v0, $t%d\n",t.getSerialNumber());
	}

	public void restore_val(Temp t)
	{
		fileWriter.format("\tmove $t%d, $v0\n",t.getSerialNumber());
	}

	// Jumps
	public void jump(String inlabel)
	{
		fileWriter.format("\tj %s\n",inlabel);
	}	

	public void jal(String inlabel)
	{
		fileWriter.format("\tjal %s\n",inlabel);
	}

	public void jr()
	{
		fileWriter.format("\tjr $ra\n\n");
	}


	// Condition commands
	public void blt(Temp oprnd1, Temp oprnd2, String label)
	{
		int i1 =oprnd1.getSerialNumber();
		int i2 =oprnd2.getSerialNumber();
		
		fileWriter.format("\tblt $t%d, $t%d, %s\n",i1,i2,label);				
	}
	public void bge(Temp oprnd1, Temp oprnd2, String label)
	{
		int i1 =oprnd1.getSerialNumber();
		int i2 =oprnd2.getSerialNumber();
		
		fileWriter.format("\tbge $t%d, $t%d, %s\n",i1,i2,label);				
	}
	public void bne(Temp oprnd1, Temp oprnd2, String label)
	{
		int i1 =oprnd1.getSerialNumber();
		int i2 =oprnd2.getSerialNumber();
		
		fileWriter.format("\tbne $t%d, $t%d, %s\n",i1,i2,label);				
	}
	public void beq(Temp oprnd1, Temp oprnd2, String label)
	{
		int i1 =oprnd1.getSerialNumber();
		int i2 =oprnd2.getSerialNumber();
		
		fileWriter.format("\tbeq $t%d, $t%d, %s\n",i1,i2,label);				
	}
	public void beqz(Temp oprnd1, String label)
	{
		int i1 =oprnd1.getSerialNumber();
				
		fileWriter.format("\tbeq $t%d, $zero, %s\n",i1,label);				
	}
	public void eq_int(Temp dst, Temp oprnd1, Temp oprnd2)
	{	
		int i1 = oprnd1.getSerialNumber();
		int i2 = oprnd2.getSerialNumber();
		int dstidx = dst.getSerialNumber();

		// MIPS pseudo-instruction: sets dst to 1 if equal, else 0
		fileWriter.format("\tseq $t%d, $t%d, $t%d\n", dstidx, i1, i2);
	}
	public void lt_int(Temp dst, Temp oprnd1, Temp oprnd2)
	{
		int i1 = oprnd1.getSerialNumber();
		int i2 = oprnd2.getSerialNumber();
		int dstidx = dst.getSerialNumber();

		// signed less-than
		fileWriter.format("\tslt $t%d, $t%d, $t%d\n", dstidx, i1, i2);
	}
	public void gt_int(Temp dst, Temp oprnd1, Temp oprnd2)
	{
		int i1 = oprnd1.getSerialNumber();
		int i2 = oprnd2.getSerialNumber();
		int dstidx = dst.getSerialNumber();

		// a > b  <=>  b < a
		fileWriter.format("\tslt $t%d, $t%d, $t%d\n", dstidx, i2, i1);
	}

	// String add 
	public void add_string(Temp dst, Temp oprnd1, Temp oprnd2){
		int i1 = oprnd1.getSerialNumber();
		int i2 = oprnd2.getSerialNumber();
		int dstidx = dst.getSerialNumber();
		
		fileWriter.format("\tmove $s0, $t%d\n",i1);
		call_runtime("$s4", "str_length");
		fileWriter.format("\tmove $s0, $t%d\n",i2);
		call_runtime("$s5", "str_length");
		fileWriter.format("\tmove $s0, $t%d\n",i1);
		fileWriter.format("\tmove $s1, $t%d\n",i2);
		call_runtime(dstidx, "str_add");


	}


	//Init constant strings 
	public void init_string(){
		while(!mgl.isQueueEmpty()){
			IrCommandConstString cmd_const_str = mgl.poll_queue();
			fileWriter.format("\t%s: .asciiz %s\n",cmd_const_str.str_const,cmd_const_str.str);	
		}
	}

	

	
	/**************************************/
	/* USUAL SINGLETON IMPLEMENTATION ... */
	/**************************************/
	private static MipsGenerator instance = null;

	/*****************************/
	/* PREVENT INSTANTIATION ... */
	/*****************************/
	protected MipsGenerator() {}

	


	public void resetFile() {
        resetFile("./output/MIPS.txt");
    }

	public void resetFile(String outputPath) {
        try {
            if (fileWriter != null) fileWriter.close();
            fileWriter = new PrintWriter(outputPath);
            fileWriter.print(".data\n");
            fileWriter.print("string_access_violation: .asciiz \"Access Violation\"\n");
            fileWriter.print("string_illegal_div_by_0: .asciiz \"Illegal Division By Zero\"\n");
            fileWriter.print("string_invalid_ptr_dref: .asciiz \"Invalid Pointer Dereference\"\n");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


	


	/******************************/
	/* GET SINGLETON INSTANCE ... */
	/******************************/
	public static MipsGenerator getInstance()
	{
		if (instance == null)
		{
			/*******************************/
			/* [0] The instance itself ... */
			/*******************************/
			instance = new MipsGenerator();

			try
			{
				/*********************************************************************************/
				/* [1] Open the MIPS text file and write data section with error message strings */
				/*********************************************************************************/
				String dirname="./output/";
				String filename=String.format("MIPS.txt");

				/***************************************/
				/* [2] Open MIPS text file for writing */
				/***************************************/
				instance.fileWriter = new PrintWriter(dirname+filename);
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}

			/*****************************************************/
			/* [3] Print data section with error message strings */
			/*****************************************************/
			instance.fileWriter.print(".data\n");
			instance.fileWriter.print("string_access_violation: .asciiz \"Access Violation\"\n");
			instance.fileWriter.print("string_illegal_div_by_0: .asciiz \"Illegal Division By Zero\"\n");
			instance.fileWriter.print("string_invalid_ptr_dref: .asciiz \"Invalid Pointer Dereference\"\n");

		}
		return instance;
	}
}
