<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../bottom.xsl"/>
    
    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>
                    Products Transfered
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
            </head>
            <body>
                <p>
                <xsl:if test="/response/success = 'success'">
                    Successfully transfered the records  
                        <xsl:for-each select="response/products/transactiondetail">
                        <a href="relativeview?id={item/relativerecord/id}"><xsl:value-of select="item/relativerecord/worldrecord/name"/></a><xsl:text> </xsl:text>
                        </xsl:for-each>
                        from the transaction <a href="transactionheaderread?id={/response/source/transactionsetup/transactionheader/id}&amp;trxnumber={/response/source/transactionsetup/transactionheader/trxnumber}">
                        <xsl:value-of select="/response/source/transactionsetup/transactionheader/notes"/></a>
                        <xsl:text> </xsl:text>in <xsl:value-of select="/response/source/transactionsetup/relativerecord/worldrecord/name"/>
                        <xsl:text> </xsl:text>
                        to the transaction <a href="transactionheaderread?id={/response/destination/transactionsetup/transactionheader/id}&amp;trxnumber={/response/destination/transactionsetup/transactionheader/trxnumber}">
                        <xsl:value-of select="/response/destination/transactionsetup/transactionheader/notes"/></a>
                        <xsl:text> </xsl:text>in <xsl:value-of select="/response/destination/transactionsetup/relativerecord/worldrecord/name"/>
                </xsl:if>
                <xsl:if test="/response/success = 'failure'">
                    <xsl:if test="/response/reason = 'RecordDuplication'">
                        The record <a href="relativeview?id={response/products/transactiondetail/item/relativerecord/id}"><xsl:value-of select="/response/products/transactiondetail/item/relativerecord/worldrecord/name"/></a> already exists with the same date, time, quanity and price.
                        Back to the <a href="transactionheaderread?id={/response/transactionsetup/transactionheader/id}&amp;trxnumber={/response/transactionsetup/transactionheader/trxnumber}">
                        transaction</a>.
                    </xsl:if>
                    <xsl:if test="/response/reason = 'ChildrenOutOfBounds'">
                        Unable to add the record <a href="relativeview?id={response/products/transactiondetail/item/relativerecord/id}"><xsl:value-of select="/response/products/transactiondetail/item/relativerecord/worldrecord/name"/></a> because the transaction will not accept any more details.
                        Back to the <a href="transactionheaderread?id={/response/transactionsetup/transactionheader/id}&amp;trxnumber={/response/transactionsetup/transactionheader/trxnumber}">
                        transaction</a>.
                    </xsl:if>
                    <xsl:if test="/response/reason = 'RecordCreation'">
                        The record <a href="relativeview?id={response/products/transactiondetail/item/relativerecord/id}"><xsl:value-of select="/response/products/transactiondetail/item/relativerecord/worldrecord/name"/></a> was not added because the record could not be created.
                        Back to the <a href="transactionheaderread?id={/response/transactionsetup/transactionheader/id}&amp;trxnumber={/response/transactionsetup/transactionheader/trxnumber}">
                        transaction</a>.
                    </xsl:if>
                </xsl:if>
                </p>
                <xsl:call-template name="copyright"/>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>