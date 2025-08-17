<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">    

    <xsl:template name="calendarhtml">
        <xsl:param name="formname">f1</xsl:param>
        <xsl:param name="align">left</xsl:param>
        <xsl:param name="addcheckbox">false</xsl:param>
        <center>
            <form name="{$formname}">
                <td align="{$align}">
                    <xsl:if test="$addcheckbox = 'true'">
                        <input type="checkbox" name="usedate" value="true"/>
                    </xsl:if>
                    <select name="year" onChange="populate(this.form,this.form.month.selectedIndex);">
                        <option value="97">1997</option>
                        <option value="98">1998</option>
                        <option value="99">1999</option>
                        <option value="00">2000</option>
                        <option value="01">2001</option>
                        <option value="02">2002</option>
                        <option value="03">2003</option>
                        <option value="04">2004</option>
                        <option value="05">2005</option>
                    </select>

                    <select name="month" onChange="populate(this.form,this.selectedIndex);">
                        <option value="01">January</option>
                        <option value="02">February</option>
                        <option value="03">March</option>
                        <option value="04">April</option>
                        <option value="05">May</option>
                        <option value="06">June</option>
                        <option value="07">July</option>
                        <option value="08">August</option>
                        <option value="09">September</option>
                        <option value="10">October</option>
                        <option value="11">November</option>
                        <option value="12">December</option>
                    </select>

                    <select name="day">
                        <option>  </option>
                        <option>  </option>
                        <option>  </option>
                        <option>  </option>
                        <option>  </option>
                        <option>  </option>
                        <option>  </option>
                    </select>
                </td>
            </form>
        </center>
    </xsl:template>
    
    <xsl:template name="presetdate">
        <xsl:param name="date"/>
        <xsl:param name="form"/>
        
        var year=<xsl:value-of select="substring($date,1,4)"/>;
        
        <xsl:value-of select="$form"/>.usedate.checked=true;
        <xsl:if test="$date=''">
            <xsl:value-of select="$form"/>.usedate.checked=false;
        </xsl:if>
        
        if ((year==1000) || (year==2010)){
            <xsl:value-of select="$form"/>.usedate.checked=false;
        }
                
        populate(<xsl:value-of select="$form"/>,<xsl:value-of select="$form"/>.month.selectedIndex);
        setYear(<xsl:value-of select="$form"/>,year);
        setMonth(<xsl:value-of select="$form"/>,<xsl:value-of select="substring($date,6,2)"/>);
        setDay(<xsl:value-of select="$form"/>,<xsl:value-of select="substring($date,9,2)"/>);
    </xsl:template>
    
    <xsl:template name="calendarscript">
        function populate(objForm,selectIndex) {
            timeA = new Date(objForm.year.options[objForm.year.selectedIndex].text, objForm.month.options[objForm.month.selectedIndex].value,1);
            timeDifference = timeA - 86400000;
            timeB = new Date(timeDifference);
            var daysInMonth = timeB.getDate();
            
            for (var i = 0; i &lt; objForm.day.length; i++) {
                objForm.day.options[0] = null;
            }
            for (var i = 0; i &lt; daysInMonth; i++) {
                objForm.day.options[i] = new Option(i+1);
            }
            objForm.day.options[0].selected = true;
        }
        
        function getDate(objForm){
            var year=objForm.year.options[objForm.year.selectedIndex].text;
            year=year+"-"+objForm.month.options[objForm.month.selectedIndex].value;
            var day=objForm.day.options[objForm.day.selectedIndex].value;
            
            if (day &lt; 10){
                year=year+"-0"+day;
            }else{
                year=year+"-"+day;
            }
            return year;
        }
        
        function setYear(objForm,year){
            for (var i = 0; i &lt; objForm.year.length; i++){
                
                if (objForm.year.options[i].text==year){
                    objForm.year.selectedIndex=i;
                }
            }
        }
        
        function setMonth(objForm,month){
            for (var i = 0; i &lt; objForm.month.length; i++){
                if (objForm.month.options[i].value==month){
                    objForm.month.selectedIndex=i;
                }
            }
        }
        
        function setDay(objForm,day){
            for (var i = 0; i &lt; objForm.day.length; i++){
                if (objForm.day.options[i].value==day){
                    objForm.day.selectedIndex=i;
                }
            }
        }
    </xsl:template>

</xsl:stylesheet>
