<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../bottom.xsl"/>
    <xsl:include href="../left.xsl"/>
    <xsl:include href="../top.xsl"/>
    <xsl:include href="../relationshippage.xsl"/>
    <xsl:include href="../catalogtable.xsl"/>

    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>
                    <xsl:value-of select="/relationships/relationship/relator"/>
                    <xsl:text> of </xsl:text>
                    <xsl:value-of select="/relationships/relationship/relatee"/>
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
            </head>
            <body>
                <xsl:call-template name="header">
                <xsl:with-param name="output-information" select="/relationships/output-information"/>
                </xsl:call-template>
                
                <xsl:call-template name="leftmargin">
                <xsl:with-param name="output-information" select="/relatives/output-information"/>
                </xsl:call-template>
                
                <div class="center">
                    <xsl:value-of select="/relationships/relationship/relator"/>
                    <xsl:text> of </xsl:text>
                    <xsl:value-of select="/relationships/relationship/relatee"/>
                    
                    <xsl:text> </xsl:text>
                    <xsl:element name="a">
                        <xsl:attribute name="href">relationshipedit?id=<xsl:value-of select="/relationships/relationship/id"/>&amp;page=<xsl:value-of select="/relationships/relationship/page/number"/>
                        </xsl:attribute>
                        Edit
                    </xsl:element>
                    <xsl:text> | </xsl:text>
                    <xsl:element name="a">
                        <xsl:attribute name="href">relationship?id=<xsl:value-of select="/relationships/relationship/id"/>&amp;page=<xsl:value-of select="/relationships/relationship/page/number"/>&amp;relativeid=<xsl:value-of select="/relationships/relativerecord/id"/>&amp;xml=true
                        </xsl:attribute>
                        XML
                    </xsl:element>
                    
                    <xsl:call-template name="relationshippage"/>
                    <table>
                        <tr>
                            <td class="tableheading">Options</td>
                            <td class="tableheading">Name</td>
                            <td class="tableheading">Description</td>
                            <xsl:call-template name="relationshipcolumnheader">
                                <xsl:with-param name="header" select="/relationships/relationship/displayfields"/>
                            </xsl:call-template>
                        </tr>
                        <xsl:call-template name="buildcatalogtable">
                            <xsl:with-param name="records" select="/relationships/relationship"/>
                            <xsl:with-param name="templateinfo" select="/relationships/templateinfo"/>
                        </xsl:call-template>
                    </table>
                </div>
                <xsl:call-template name="copyright"/>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
