import java_cup.runtime.*;
%%
%class Lexer
%line
%column
%cupsym TokenNames
%cup

%xstate COMMENT1
%xstate COMMENT2
/****************/
/* DECLARATIONS */
/****************/
/*****************************************************************************/   
/* Code between %{ and %}, both of which must be at the beginning of a line, */
/* will be copied verbatim (letter to letter) into the Lexer class code.     */
/* Here you declare member variables and functions that are used inside the  */
/* scanner actions.                                                          */  
/*****************************************************************************/   
%{
	/*********************************************************************************/
	/* Create a new java_cup.runtime.Symbol with information about the current token */
	/*********************************************************************************/
	private Symbol symbol(int type)               {return new Symbol(type, yyline, yycolumn);}
	private Symbol symbol(int type, Object value) {return new Symbol(type, yyline, yycolumn, value);}
	public int getLine()    { return yyline + 1; }
	public int getTokenStartPosition() { return yycolumn + 1; }
%}






LETTER			= [A-Za-z]
DIGIT			= [0-9]
PUNCT			= [()\[\]\{\}\?\!\+\-\*/\.;]
NEW_LINE		= \r\n|[\r\n]
MINOR_SPACE 	= [ \t\f]
WHITE_SPACE		= {NEW_LINE} | {MINOR_SPACE}

DUMMY_INTEGER	= 0{DIGIT}+
INTEGER			= 0 | [1-9]{DIGIT}*

ID 				= {LETTER}({DIGIT} | {LETTER})*

STRING			 = \"{LETTER}*\"
NOT_CLOSED_STRING = \"{LETTER}*
ALL_STRING 		= \"[^\"]*\"

COMMENT_CHARS_2_OK_NO_STAR =			[A-Za-z0-9\(\)\[\]\{\}\?\!\+\-\/\.; \t\f\r\n]
COMMENT_CHARS_1_OK_NO_NEW_LINE = 		[A-Za-z0-9\(\)\[\]\{\}\?\!\+\-\*\/\.; \t\f]












%%
/* the usual state*/
<YYINITIAL> {
{WHITE_SPACE}				{}
	"//"					 { yybegin(COMMENT1); }
	"/*"					 { yybegin(COMMENT2); }
	"+"						{ return symbol(TokenNames.PLUS);}
	"-"						{ return symbol(TokenNames.MINUS);}
	"*"						{ return symbol(TokenNames.TIMES);}
	"/"						{ return symbol(TokenNames.DIVIDE);}
	"("						{ return symbol(TokenNames.LPAREN);}
	")"						{ return symbol(TokenNames.RPAREN);}
	"["						{ return symbol(TokenNames.LBRACK);}
	"]"						{ return symbol(TokenNames.RBRACK);}
	"{"						{ return symbol(TokenNames.LBRACE);}
	"}"						{ return symbol(TokenNames.RBRACE);}
	","						{ return symbol(TokenNames.COMMA);}
	"."						{ return symbol(TokenNames.DOT);}
	";"						{ return symbol(TokenNames.SEMICOLON);}
	"int"					{ return symbol(TokenNames.TYPE_INT);}
	"string"				{ return symbol(TokenNames.TYPE_STRING);}
	"void"					{ return symbol(TokenNames.TYPE_VOID);}
	":="					{ return symbol(TokenNames.ASSIGN);}
	"="						{ return symbol(TokenNames.EQ);}
	"<"						{ return symbol(TokenNames.LT);}
	">"						{ return symbol(TokenNames.GT);}
	"array"					{ return symbol(TokenNames.ARRAY);}
	"class"					{ return symbol(TokenNames.CLASS);}
	"return"				{ return symbol(TokenNames.RETURN);}
	"while"					{ return symbol(TokenNames.WHILE);}
	"if"					{ return symbol(TokenNames.IF);}
	"else"					{ return symbol(TokenNames.ELSE);}
	"new"					{ return symbol(TokenNames.NEW);}
	"extends"				{ return symbol(TokenNames.EXTENDS);}
	"nil"					{ return symbol(TokenNames.NIL);}
	{STRING}				{return symbol(TokenNames.STRING,  yytext());}
	{ALL_STRING}			{throw new LexicalError("illegal string found");}
	{NOT_CLOSED_STRING}		{throw new LexicalError("unclosed string found");}

	{INTEGER}				{ 
								String s = yytext();
								if(s.length() < 5 || (s.length() == 5 && s.compareTo("32767") <= 0))
								return symbol(TokenNames.NUMBER	, Integer.valueOf(yytext()));
								throw new LexicalError("invalid int with value greater than (1<<15) - 1");
							}
	{DUMMY_INTEGER} 		{throw new LexicalError("invalid int with leading zeros");}


	{ID}					{ return symbol(TokenNames.ID		,yytext());}
	<<EOF>>					{ return symbol(TokenNames.EOF);}
	.						{throw new LexicalError("illegal syntax:" + yytext());}
}

/*states for comments*/
<COMMENT1> {
    {COMMENT_CHARS_1_OK_NO_NEW_LINE}+       {}
    {NEW_LINE}          					{ yybegin(YYINITIAL); }
    <<EOF>>             					{ yybegin(YYINITIAL); return symbol(TokenNames.EOF); }
    .                    					{ throw new LexicalError("invalid char in comment"); }
}

<COMMENT2> {
    "*/"                					{ yybegin(YYINITIAL); }
    {COMMENT_CHARS_2_OK_NO_STAR}+ 			{}
    "*"                 					{}
    <<EOF>>             					{ throw new LexicalError("unclosed comment started with /*"); }
    .                 					   { throw new LexicalError("invalid char in comment"); }
}
