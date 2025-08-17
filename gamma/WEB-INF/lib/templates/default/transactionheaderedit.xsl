<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../bottom.xsl"/>
    <xsl:include href="../left.xsl"/>
    <xsl:include href="../top.xsl"/>
    <xsl:include href="../javascript.xsl"/>

    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>
                    <xsl:value-of select="/transactionheaders/transactionsetup/relativerecord/worldrecord/name"/>
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
                <SCRIPT LANGUAGE="JavaScript">
                    <xsl:call-template name="getselectedvalues"/>
                    
                    function transferRecords(form){
                        var detailIds=getSelectedValues(form);
                        window.location="transferdetails?detailids="+detailIds+"<xsl:text disable-output-escaping="yes">&amp;</xsl:text>headerid="+<xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/id"/>+"<xsl:text disable-output-escaping="yes">&amp;</xsl:text>trxnumber="+<xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/trxnumber"/>;
                    }
                    
                    function deleteRecords(form){
                        var detailIds=getSelectedValues(form);
                        window.location="removedetailproduct?detailid="+detailIds;
                    }
                </SCRIPT>
            </head>
            <body>
                <xsl:call-template name="header">
                <xsl:with-param name="output-information" select="/transactionheaders/output-information"/>
                </xsl:call-template>
                
                <xsl:call-template name="leftmargin">
                <xsl:with-param name="output-information" select="/transactionheaders/output-information"/>
                </xsl:call-template>
                
                <div class="center">
                    <p>
                        <xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/notes"/>
                        <xsl:text> </xsl:text>
                        <xsl:element name="a">
                            <xsl:attribute name="href">transactionheaderread?id=<xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/id"/>&amp;trxnumber=<xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/trxnumber"/>
                            </xsl:attribute>
                            Stop Editing
                        </xsl:element>
                        <xsl:text> | </xsl:text>
                        <xsl:element name="a">
                            <xsl:attribute name="href">transactionheaderread?id=<xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/id"/>&amp;trxnumber=<xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/trxnumber"/>&amp;xml=true
                            </xsl:attribute>
                            XML
                        </xsl:element>
                    </p>
                    <p>
                        From: <a href="relativeview?id={/transactionheaders/transactionsetup/transactionheader/source/relativerecord/id}"><xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/source/relativerecord/worldrecord/name"/></a>
                        <xsl:text> To </xsl:text>
                        <a href="relativeview?id={/transactionheaders/transactionsetup/transactionheader/source/relativerecord/id}"><xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/destination/relativerecord/worldrecord/name"/></a>
                    </p>
                    <P>
                        <xsl:element name="a">
                            <xsl:attribute name="href">detailproductlist?headerid=<xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/id"/>&amp;trxnumber=<xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/trxnumber"/>
                            </xsl:attribute>
                            Add Product
                        </xsl:element>
                    </P>
                    <p>
                        Details
                    </p>
                    <xsl:element name="form">
                    <xsl:attribute name="method">post</xsl:attribute>
                    <xsl:attribute name="action">transactionheaderedit?id=<xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/id"/>&amp;trxnumber=<xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/trxnumber"/></xsl:attribute>
                        <table>
                            <tr>
                                <td>Delete</td>
                                <td>Product</td>
                                <td>Date</td>
                                <td>Quantity</td>
                                <td>Cost</td>
                                <td>Total</td>
                            </tr>
                            <xsl:for-each select="/transactionheaders/transactionsetup/transactionheader/transactiondetail">
                                <tr>
                                    <td>
                                        <xsl:if test="status = '0'">
                                            <input>
                                                <xsl:attribute name="type">checkbox</xsl:attribute> 
                                                <xsl:attribute name="value"><xsl:value-of select="id"/></xsl:attribute>
                                                <xsl:attribute name="name">checkbox</xsl:attribute>
                                            </input>
                                        </xsl:if>
                                    </td>
                                    <td><a href="relativeview?id={item/relativerecord/id}"><xsl:value-of select="item/relativerecord/worldrecord/name"/></a></td>
                                    <td><xsl:value-of select="date"/></td>
                                    <td>
                                    <xsl:if test="status = '0'">
                                        <xsl:element name="input">
                                            <xsl:attribute name="type">text</xsl:attribute>
                                                <xsl:attribute name="name">field-<xsl:value-of select="tableid"/>-<xsl:value-of select="id"/>-quantity</xsl:attribute>
                                            <xsl:attribute name="value"><xsl:value-of select="quantity"/></xsl:attribute>
                                        </xsl:element>
                                    </xsl:if>
                                    <xsl:if test="status != '0'">
                                        <xsl:value-of select="quantity"/>
                                    </xsl:if>
                                    </td>
                                    <td>$<xsl:value-of select="rate"/></td>
                                    <td>$<xsl:value-of select="total"/></td>
                                </tr>
                            </xsl:for-each>
                            <tr>
                                <td> </td>
                                <td> </td>
                                <td> </td>
                                <td><b>Total</b></td>
                                <td><b>$<xsl:value-of select="/transactionheaders/transactionsetup/transactionheader/amount"/></b></td>
                            </tr>
                        </table>
                    <p><input type="submit" name="Save" value="Save"/>
                    <xsl:text> </xsl:text>
                    <input type="button" name="delete" value="Delete" onclick="deleteRecords(this.form)"/>
                    <xsl:text> </xsl:text>
                    <input type="button" name="transfer" value="Transer" onclick="transferRecords(this.form)"/></p>
                    </xsl:element>
                </div>
                <xsl:call-template name="copyright"/>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
