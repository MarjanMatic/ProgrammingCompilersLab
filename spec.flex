// import sekcija

%%

// sekcija opcija i deklaracija
%class MPLexer
%function next_token
%line
%column
%debug
%type Yytoken

%eofval{
return new Yytoken( sym.EOF, null, yyline, yycolumn);
%eofval}

%{
//dodatni clanovi generisane klase
KWTable kwTable = new KWTable();
Yytoken getKW()
{
	return new Yytoken( kwTable.find( yytext() ),
	yytext(), yyline, yycolumn );
}
%}

//stanja
%xstate KOMENTAR
//makroi
slovo = [a-zA-Z]
cifra = [0-9]
oktalna = [0-7]
hexa = [0-9a-fA-F]

%%

// pravila
"//" { yybegin( KOMENTAR ); }
<KOMENTAR>~[\n\r] { yybegin( YYINITIAL ); }

[\t\n\r ] { ; }
\[ { return new Yytoken( sym.LEFTSQRPAR, yytext(), yyline, yycolumn ); }
\] { return new Yytoken( sym.RIGHTSQRPAR, yytext(), yyline, yycolumn ); }

//operatori
\+ { return new Yytoken( sym.PLUS,yytext(), yyline, yycolumn ); }
\- { return new Yytoken( sym.MINUS,yytext(), yyline, yycolumn ); }
//separatori
; { return new Yytoken( sym.SEMICOLON, yytext(), yyline, yycolumn ); }
, { return new Yytoken( sym.COMMA, yytext(), yyline, yycolumn ); }
:= { return new Yytoken( sym.ASSIGN, yytext(), yyline, yycolumn ); }

//konstante
{cifra}+|0{oktalna}+|0x{hexa}+ { return new Yytoken( sym.CONST, yytext(), yyline, yycolumn ); }
0\.{cifra}+(E[+-]?{cifra}+)? { return new Yytoken( sym.CONST, yytext(), yyline, yycolumn ); }
"true"|"false" { return new Yytoken( sym.CONST, yytext(), yyline, yycolumn ); }
//kljucne reci
{slovo}+ { return getKW(); }
//identifikatori
{slovo}({slovo}|{cifra})* { return new Yytoken(sym.ID, yytext(),yyline, yycolumn ); }
//obrada gresaka
. { if (yytext() != null && yytext().length() > 0) System.out.println( "ERROR: " + yytext() ); }
