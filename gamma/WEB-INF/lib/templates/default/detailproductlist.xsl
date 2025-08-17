<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../bottom.xsl"/>
    <xsl:include href="../catalogselecttable.xsl"/>
    <xsl:include href="../javascript.xsl"/>
    
    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>
                    Select an item
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
                <SCRIPT LANGUAGE="JavaScript">
                    <xsl:call-template name="closewindow"/>
                    <xsl:call-template name="addtransactiondetail"/>
                </SCRIPT>
            </head>
            <body>
                <p>Select one or more items from the list below.</p>
                <form name="selection">
                    <table>
                        <tr>
                            <td class="tableheading">Select</td>
                            <td class="tableheading">Product</td>
                            <td class="tableheading">Description</td>
                            <xsl:call-template name="relationshipcolumnheader">
                                <xsl:with-param name="header" select="/products/relationship/displayfields"/>
                            </xsl:call-template>
                        </tr>
                        <xsl:call-template name="buildcatalogselecttable">
                            <xsl:with-param name="records" select="/products/relationship"/>
                            <xsl:with-param name="selectionbox" select="'true'"/>
                            <xsl:with-param name="servlet" select="'detailproductlist'"/>
                            <xsl:with-param name="postlink" select="concat('&amp;trxnumber=',/products/lastparameters/trxnumber,'&amp;headerid=',/products/lastparameters/headerid)"/>
                        </xsl:call-template>
                    </table>
                
                    <input type="button" name="Okay" value="Okay" onClick="addTransactionDetail(this.form)"/>
                    <input type="button" name="Close" value="Close" onclick="closeWindow()"/>
                </form>
                <xsl:call-template name="copyright"/>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
